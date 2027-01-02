'use strict';
/*
 * WebXR smoke test for the actual GWT app. Only the headset and its two
 * tracked controllers are virtual. The app's own canvas renderer, programs,
 * shared simulation, postprocessing and HUD all run normally in Chromium.
 * From the project root after Maven packaging, with Playwright installed.
 *   python3 -m http.server 8598 -d web/target/site &
 *   node extras/xrtest.cjs http://127.0.0.1:8598/
 */
const {chromium}=require('playwright');
const path=require('node:path'),fs=require('node:fs'),assert=require('node:assert/strict');
const url=process.argv[2]||'http://127.0.0.1:8598/';
const outdir=process.env.XR_OUT||fs.mkdtempSync(path.join(require('node:os').tmpdir(),'hamsphere-xr-'));
fs.mkdirSync(outdir,{recursive:true});
const save=(name,encoded)=>fs.writeFileSync(path.join(outdir,name+'.png'),Buffer.from(encoded.split(',')[1],'base64'));

function installXR(){
  const probe=window.probe={tries:[],sessions:[],states:[],errors:[],frames:0,poses:[],reads:0,compatible:0,block:true};
  window.addEventListener('unhandledrejection',evt=>probe.errors.push(String(evt.reason)));
  window.addEventListener('error',evt=>probe.errors.push(String(evt.message)));
  const set=(object,key,value)=>Object.defineProperty(object,key,{value,writable:true,configurable:true});
  // A draw command by itself does not prove that the avatar survived the
  // mirror clip plane. Compare output in a small central tile around the draw.
  const portraitTile=gl=>{
    const [x,y,w,h]=gl.getParameter(gl.VIEWPORT),size=96,tile=new Uint8Array(size*size*4);
    gl.readPixels(x+(w-size)/2,y+(h-size)/2,size,size,gl.RGBA,gl.UNSIGNED_BYTE,tile);
    return tile;
  };
  // Record physical viewport used at draw time. A viewport call on its own
  // is insufficient if the Java renderer subsequently resets it to zero.
  for(const cl of [window.WebGLRenderingContext,window.WebGL2RenderingContext]){
    if(!cl) continue;
    const proto=cl.prototype;
    set(proto,'makeXRCompatible',async function(){probe.compatible++;});
    for(const name of ['drawArrays','drawElements']){
      const orig=proto[name];
      set(proto,name,function(...args){
        if(probe.drawing){
          if(this.getParameter(this.FRAMEBUFFER_BINDING)===probe.session.renderState.baseLayer.framebuffer){
            let vp=[...this.getParameter(this.VIEWPORT)].join(',');
            probe.drawing[vp]=(probe.drawing[vp]||0)+1;
            probe.last[vp]=args[1];
            if(probe.portrait){
              if(probe.capture&&this.getUniformLocation(this.getParameter(this.CURRENT_PROGRAM),'u_coat')!==null){
                const before=portraitTile(this),result=orig.apply(this,args),after=portraitTile(this);
                let pixels=0;
                for(let i=0;i<before.length;i+=4)
                  if(before[i]!==after[i]||before[i+1]!==after[i+1]||before[i+2]!==after[i+2])pixels++;
                probe.coat[vp]=(probe.coat[vp]||0)+pixels;
                return result;
              }
              probe.lastClip[vp]=this.isEnabled(this.SCISSOR_TEST)?[...this.getParameter(this.SCISSOR_BOX)].join(','):null;
            }
          }else probe.otherTargets++;
        }
        return orig.apply(this,args);
      });
    }
  }
  // Real offscreen colour+depth attachments, deliberately padded on all sides.
  class XRWebGLLayer {
    constructor(session,gl,init={}){
      if(!gl?.canvas) throw Error('Missing original GL context');
      // Keep the same asymmetric frusta, but capture the portrait with finer detail.
      const k=this.scale=probe.portrait?3:1;
      this.framebufferWidth=468*k;this.framebufferHeight=216*k;
      this.session=session;this.gl=gl;this.antialias=false;
      this.vps={left:{x:6*k,y:8*k,width:220*k,height:196*k},right:{x:239*k,y:10*k,width:220*k,height:196*k}};
      this.framebuffer=gl.createFramebuffer();
      const [oldF,oldT,oldR]=[gl.FRAMEBUFFER_BINDING,gl.TEXTURE_BINDING_2D,gl.RENDERBUFFER_BINDING].map(p=>gl.getParameter(p));
      gl.bindFramebuffer(gl.FRAMEBUFFER,this.framebuffer);
      this.tex=gl.createTexture();gl.bindTexture(gl.TEXTURE_2D,this.tex);
      gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA,this.framebufferWidth,this.framebufferHeight,0,gl.RGBA,gl.UNSIGNED_BYTE,null);
      gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MIN_FILTER,gl.LINEAR);
      gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_WRAP_S,gl.CLAMP_TO_EDGE);
      gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_WRAP_T,gl.CLAMP_TO_EDGE);
      gl.framebufferTexture2D(gl.FRAMEBUFFER,gl.COLOR_ATTACHMENT0,gl.TEXTURE_2D,this.tex,0);
      this.depth=gl.createRenderbuffer();gl.bindRenderbuffer(gl.RENDERBUFFER,this.depth);
      gl.renderbufferStorage(gl.RENDERBUFFER,gl.DEPTH_COMPONENT16,this.framebufferWidth,this.framebufferHeight);
      gl.framebufferRenderbuffer(gl.FRAMEBUFFER,gl.DEPTH_ATTACHMENT,gl.RENDERBUFFER,this.depth);
      if(gl.checkFramebufferStatus(gl.FRAMEBUFFER)!==gl.FRAMEBUFFER_COMPLETE)throw Error('incomplete test FBO');
      gl.bindTexture(gl.TEXTURE_2D,oldT);gl.bindRenderbuffer(gl.RENDERBUFFER,oldR);gl.bindFramebuffer(gl.FRAMEBUFFER,oldF);
    }
    getViewport(view){return this.vps[view.eye]}
    static getNativeFramebufferScaleFactor(){return 1}
    read(){
      const w=this.framebufferWidth,h=this.framebufferHeight,k=this.scale;
      const gl=this.gl,all=new Uint8Array(w*h*4),old=gl.getParameter(gl.FRAMEBUFFER_BINDING);
      gl.bindFramebuffer(gl.FRAMEBUFFER,this.framebuffer);
      gl.readPixels(0,0,w,h,gl.RGBA,gl.UNSIGNED_BYTE,all);
      gl.bindFramebuffer(gl.FRAMEBUFFER,old);
      const pixels=(v)=>{let b=[];for(let y=0;y<v.height;y+=k)for(let x=0;x<v.width;x+=k){
        let i=4*((y+v.y)*w+v.x+x);b.push(all[i],all[i+1],all[i+2]);
      }return b};
      const left=pixels(this.vps.left),right=pixels(this.vps.right);
      const avg=b=>b.reduce((a,b)=>a+b,0)/b.length;
      const spread=b=>{let m=avg(b);return Math.sqrt(avg(b.map(v=>(v-m)**2)))};
      const diff=avg(left.map((v,i)=>Math.abs(v-right[i])));
      const count=b=>{let s=new Set();for(let i=0;i<b.length;i+=3)s.add((b[i]<<16)+(b[i+1]<<8)+b[i+2]);return s.size};
      const canvas=document.createElement('canvas');canvas.width=w;canvas.height=h;
      const ctx=canvas.getContext('2d'),im=ctx.createImageData(w,h);
      for(let i=0;i<h;i++)im.data.set(all.subarray(i*w*4,(i+1)*w*4),(h-1-i)*w*4);
      ctx.putImageData(im,0,0);
      // The reflected shell is ~42 px across at scale 1. Ignore the HUD and
      // the large foreground hands by sampling only inside that circle.
      let motion;
      if(probe.portrait){
        if(this.before)motion=Object.values(this.vps).map((v,j)=>{
          const cx=v.x+(110+(j===0?7:-7))*k,cy=v.y+98*k;
          let changed=0;
          for(let y=-19*k;y<=19*k;y++)for(let x=-19*k;x<=19*k;x++){
            if(x*x+y*y>(19*k)**2)continue;
            const i=4*((cy+y)*w+cx+x);
            if(Math.abs(all[i]-this.before[i])+Math.abs(all[i+1]-this.before[i+1])+Math.abs(all[i+2]-this.before[i+2])>35)changed++;
          }
          return changed;
        });
        this.before=all;
      }
      return {distinct:[count(left),count(right)],sd:[spread(left),spread(right)],diff,motion,image:canvas.toDataURL(),err:gl.getError()};
    }
  }
  const pose=(x,y,z,yaw=0)=>({
    position:{x,y,z,w:1},orientation:{x:0,y:Math.sin(yaw/2),z:0,w:Math.cos(yaw/2)},
    matrix:new Float32Array([Math.cos(yaw),0,-Math.sin(yaw),0,0,1,0,0,Math.sin(yaw),0,Math.cos(yaw),0,x,y,z,1])
  });
  function makePad(name){
    return {
      handedness:name,profiles:['oculus-touch-v3','generic-trigger-squeeze-thumbstick'],
      gripSpace:{name},targetRaySpace:{name},targetRayMode:'tracked-pointer',
      gamepad:{id:'',index:-1,mapping:'xr-standard',connected:true,axes:[0,0,0,0],
        buttons:Array.from({length:7},()=>({pressed:false,value:0,touched:false}))}
    };
  }
  class XRSession extends EventTarget{
    constructor(){
      super();this.inputSources=[makePad('right'),makePad('left')];
      this.visibilityState='visible';this.renderState={depthNear:.1,depthFar:1000,baseLayer:null};
      this.environmentBlendMode='opaque';this.next=0;this.frameRate=72;
      this.time=performance.now();this.queue=new Map();this.ended=false;
      this.space=new EventTarget();this.pressed('right',0,true);
    }
    pressed(hand,n,down){
      const b=this.inputSources.find(p=>p.handedness===hand).gamepad.buttons[n];
      b.pressed=b.touched=down;b.value=+down;
    }
    updateRenderState(rs){Object.assign(this.renderState,rs)}
    async requestReferenceSpace(type){this.reference=type;return this.space}
    requestAnimationFrame(fn){if(this.ended)throw Error('RAF after exit');this.queue.set(++this.next,fn);return this.next}
    cancelAnimationFrame(id){this.queue.delete(id)}
    async end(){
      if(this.ended)return;
      this.ended=true;this.queue.clear();
      const e=new Event('end');this.dispatchEvent(e);this.onend?.(e);
    }
    getViewer(yaw){
      const n=this.renderState.depthNear,f=this.renderState.depthFar;
      return {
        transform:pose(0,1.42,0,yaw),
        views:['left','right'].map((eye,j)=>{
          let s=j*2-1;
          return {eye,transform:pose(.0315*s*Math.cos(yaw),1.42,-.0315*s*Math.sin(yaw),yaw),
            projectionMatrix:new Float32Array([.96,0,0,0, 0,1,0,0, s*.052,0,-(f+n)/(f-n),-1,0,0,-2*f*n/(f-n),0])};
        })
      }
    }
    tick({left=0,right=0,yaw=0,shot=false,noHead=false,lost=null,handY=null,elapsed=40}={}){
      if(this.ended||this.queue.size!==1)throw Error('Expected one live RAF. Got '+this.queue.size+' ended='+this.ended);
      let [idx,raf]=this.queue.entries().next().value;this.queue.delete(idx);this.time+=elapsed;
      const frame={session:this,predictedDisplayTime:this.time,
        getViewerPose:()=>noHead?null:this.getViewer(yaw),
        getPose:(space,base)=>{
          const s=space.name==='left'?-1:1;probe.poses.push(space.name);
          if(space.name===lost)return null;
          if(s<0&&handY!==null)return {transform:pose(-.38,handY,-.42),emulatedPosition:false};
          const t=s<0?left:right;
          return {transform:pose(s*.20,1.42-.25-.19*t,-.49+.34*t),emulatedPosition:false};
        }};
      probe.drawing={};probe.last={};probe.otherTargets=0;probe.capture=shot;probe.coat={};probe.lastClip={};
      raf(this.time,frame);
      const draw=probe.drawing;probe.drawing=null;probe.frames++;
      return {draw,hud:probe.last,coat:probe.coat,lastClip:probe.lastClip,other:probe.otherTargets,shot:shot?this.renderState.baseLayer.read():null};
    }
  }
  class XRSystem extends EventTarget{
    isSessionSupported(mode){return Promise.resolve(mode==='immersive-vr')}
    async requestSession(mode,options){
      probe.tries.push({mode,options,activation:navigator.userActivation?.isActive});
      if(mode!=='immersive-vr')throw new DOMException('mode','NotSupportedError');
      if(probe.block)throw new DOMException('Synthetic denial','NotAllowedError');
      const s=new XRSession();probe.sessions.push(s);probe.session=s;return s;
    }
  }
  set(window,'XRWebGLLayer',XRWebGLLayer);set(window,'XRSystem',XRSystem);set(window,'XRSession',XRSession);set(navigator,'xr',new XRSystem());
  // Read public UI state only. The simulation and input hooks are untouched.
  function watch(name,fn){
    let curr;
    Object.defineProperty(window,name,{configurable:true,
      get(){return curr},
      set(cb){curr=function(...args){fn(...args);return cb.apply(this,args)}}});
  }
  watch('paintGame',state=>{window.lastScreen={...state};probe.reads++});
  watch('hamVRStatus',(s,msg)=>{probe.states.push([s,msg]);console.log('XR status',s,msg||'')});
}
async function main(){
  const browser=await chromium.launch({executablePath:process.env.CHROME||undefined,args:['--enable-unsafe-swiftshader','--use-gl=angle','--use-angle=swiftshader']});
  console.log('Writing stereo frames to',outdir);
  const issues=[];
  const page=await browser.newPage({viewport:{width:736,height:460}});
  page.setDefaultTimeout(50000);
  page.on('pageerror',e=>{console.error('Page error',e);issues.push(e.message)});
  page.on('dialog',d=>{console.error('Dialog',d.message());issues.push(d.message());d.dismiss()});
  page.on('console',m=>{
    if(/XR status|HamSphere WebXR/i.test(m.text()))console.log('XR/browser',m.text());
    if(m.type()==='error'||/WebGL: INVALID|framebuffer is incomplete/i.test(m.text())){
      console.error('GL/browser',m.text());issues.push(m.text());
    }
  });
  await page.addInitScript(installXR);
  async function until(state){await page.waitForFunction(s=>probe.states.at(-1)?.[0]===s,state)}
  async function running(n){await page.waitForFunction(n=>{if(probe.states.at(-1)?.[0]==='error')throw Error(probe.states.at(-1)[1]);return probe.sessions.length>=n&&probe.session?.queue?.size===1},n)}
  function validate(frame,name,portrait=false){
    const {shot,draw}=frame;const {image,...stats}=shot;
    save(name,image);
    console.log(name,draw,stats,frame.hud,portrait?frame.coat:'');
    assert.equal(shot.err,0,'WebGL error');
    for(const eye of portrait?['18,24,660,588','717,30,660,588']:['6,8,220,196','239,10,220,196']){
      assert.ok(draw[eye]>3,'Draws viewport '+eye);
      if(portrait){
        assert.ok(frame.coat[eye]>100,'Visible textured hamster mesh in '+eye);
        assert.equal(frame.lastClip[eye],eye,'Restore scissor before HUD for '+eye);
      }
    }
    assert.ok(shot.distinct.every(n=>n>80),'Both rendered eyes must survive side-by-side clears');
    assert.ok(shot.diff>.5,'Different images for left and right eyes');
  }
  try {
    await page.goto(url);
    await page.waitForFunction(()=>window.lastScreen&&window.hamVR);
    await page.locator('#vrEnter').waitFor({state:'visible'});
    console.log('Ready',await page.evaluate(()=>[probe.states,lastScreen.room]));
    assert.equal(await page.evaluate(()=>lastScreen.strokes),0);
    await page.locator('#vrEnter').click();
    await until('error');await page.locator('#vrMessage').waitFor({state:'visible'});
    console.log('Rejected as expected',await page.locator('#vrMessage').innerText());
    await page.evaluate(()=>probe.block=false);
    await page.locator('#vrEnter').click();await running(1);
    const intro=await page.evaluate(()=>{
      let s=probe.session;
      let event=new Event('select');event.inputSource=s.inputSources[0];s.dispatchEvent(event);
      const first=s.tick({shot:true});s.tick();
      s.pressed('right',0,false);s.tick();s.tick();
      return {first,ref:s.reference,compatible:probe.compatible,tries:probe.tries};
    });
    console.log('Accepted',intro.ref,intro.compatible,intro.tries);
    assert.equal(intro.ref,'local');
    assert.ok(intro.tries.every(t=>t.activation===true),'Requires a real user gesture');
    validate(intro.first,'stereo');
    const {journal,close}=await page.evaluate(()=>{
      const s=probe.session;
      s.pressed('right',4,true);
      s.tick();s.tick();
      const journal=s.tick({shot:true});
      s.pressed('right',4,false);s.tick();
      s.pressed('right',4,true);s.tick();
      s.pressed('right',4,false);const close=s.tick({shot:true});
      return {journal,close};
    });
    validate(journal,'journal');validate(close,'game');
    for(const k of ['6,8,220,196','239,10,220,196']){
      // The content is one SpriteBatch per eye. Compare pixel colours below.
      assert.ok(journal.hud[k]>close.hud[k]*2,'Opening journal changes both HUD batches');
    }
    assert.notEqual(journal.shot.image,close.shot.image);
    const {turn,elapsed}=await page.evaluate(()=>{
      const s=probe.session;
      // A trigger, a lost hand and a head turn must all leave stationary paws idle.
      s.tick({lost:'left'});s.pressed('left',0,true);s.tick({lost:'left'});
      s.tick();s.tick();s.pressed('left',0,false);s.tick();s.tick();
      s.pressed('left',0,true);s.pressed('left',1,true);
      for(let i=0;i<5;i++)s.tick();
      s.pressed('left',0,false);s.tick();
      s.pressed('right',0,true);s.tick();s.tick();s.pressed('right',0,false);
      s.tick();s.tick();
      s.pressed('left',1,false);
      const turn=s.tick({yaw:-.45,shot:true});
      const elapsed=probe.frames;
      return {turn,elapsed};
    });
    console.log('Frames',elapsed);validate(turn,'turned');
    await page.evaluate(async()=>{probe.previous=probe.reads;await probe.session.end()});
    await page.waitForFunction(()=>probe.reads>probe.previous&&!lastScreen.journal&&!lastScreen.paused);
    const result=await page.evaluate(()=>({strokes:lastScreen.strokes,paused:lastScreen.paused,
      frames:probe.frames,clock:lastScreen.clock,poses:probe.poses.length,states:probe.states,reads:probe.reads}));
    console.log('After exit',result);
    assert.equal(result.strokes,0,'No strokes from triggers, reacquisition or head turns');
    assert.ok(result.poses>=result.frames*2,'One pose each hand for every active frame');
    await page.locator('#vrButton').click();await running(2);
    const again=await page.evaluate(()=>{
      const s=probe.session; s.tick();s.pressed('right',0,false);
      return s.tick({shot:true});
    });
    validate(again,'reentry');
    const strokes=await page.evaluate(()=>{
      const s=probe.session;
      // Two deliberate sweeps without button input. Trace the same path back
      // after each push, with the other hand staying completely still.
      const shots=[];
      for(const hand of ['left','right']){
        for(let i=1;i<=10;i++){
          const frame=s.tick({[hand]:i/10,elapsed:30,shot:i===10});
          if(i===10)shots.push(frame);
        }
        for(let i=1;i<=6;i++)s.tick({[hand]:1-i/6,elapsed:30});
      }
      return shots;
    });
    validate(strokes[0],'left-push');validate(strokes[1],'right-push');
    // Y on the left Touch controller should end a re-entered session.
    await page.evaluate(()=>{
      probe.previous=probe.reads;
      probe.session.pressed('left',5,true);probe.session.tick();
    });
    await page.waitForFunction(()=>probe.session.ended&&probe.reads>probe.previous&&!lastScreen.paused);
    const final=await page.evaluate(()=>[lastScreen.strokes,probe.states.at(-1)?.[0]]);
    assert.deepEqual(final,[2,'ended'],'Only the two downward strokes count, never their returns');
    console.log('Re-entry and clean Y exit',final);
    assert.deepEqual(await page.evaluate(()=>probe.errors),[]);

    // Replay the real checkpoint with the hamster positioned just behind
    // Barney's ball. No paw strokes, so only grip can move the ball sideways.
    const slot='HamSphere-House:campaigns';
    const saved=await page.evaluate(key=>localStorage.getItem(key),slot);
    assert.match(saved,/^H[234],0,/);
    const fields=saved.split(','),first=11+28; // header, then one flag per area
    assert.equal(fields[first],'0');
    const x=+fields[first+1],z=+fields[first+3];
    fields.splice(8,3,x,z+.29,0);
    await page.addInitScript(key=>{
      if(sessionStorage.fixture)localStorage.setItem(key,sessionStorage.fixture);
    },slot);
    async function replay(portrait=false){
      await page.evaluate(value=>sessionStorage.fixture=value,fields.join(','));
      await page.reload();
      await page.locator('#vrEnter').waitFor({state:'visible'});
      await page.evaluate(v=>{probe.block=false;probe.portrait=v},portrait);
      await page.locator('#vrEnter').click();await running(1);
    }
    await replay();
    const grip=await page.evaluate(async()=>{
      const s=probe.session;
      s.tick();s.pressed('right',0,false);s.tick();
      s.pressed('left',1,true);
      for(let i=0;i<5;i++)s.tick();
      // Keep turning through a brief occlusion and hand off to the other grip.
      for(let i=1;i<=12;i++){
        if(i===6)s.pressed('right',1,true);
        if(i===7)s.pressed('left',1,false);
        s.tick({yaw:-i*.10,lost:i===4?'left':null});
      }
      for(let i=0;i<6;i++)s.tick({yaw:-1.2});
      const frame=s.tick({yaw:-1.2,shot:true});
      s.pressed('right',1,false);
      for(let i=12;i>=0;i--)s.tick({yaw:-i*.10});
      await s.end();
      return frame;
    });
    validate(grip,'grip');
    await until('ended');
    const after=(await page.evaluate(key=>localStorage.getItem(key),slot)).split(',');
    assert.equal(after[3],fields[3],'Grip must never add a paw stroke');
    assert.ok(+after[first+1]>x+.10,'Ball should stay to the right after turning, releasing and facing forward');
    console.log('Grip displacement',+after[first+1]-x);
    assert.deepEqual(await page.evaluate(()=>probe.errors),[]);
    // Face the hall mirror from 34 cm. Keep the simulation clock fixed
    // between exposures, moving only the left controller in tracked space.
    fields[1]='6';fields.splice(8,3,2.13,5.02,Math.PI/2);
    await replay(true);
    const views=await page.evaluate(async()=>{
      const s=probe.session;
      s.tick();s.pressed('right',0,false);
      for(let i=0;i<6;i++)s.tick({handY:1.16});
      const still=s.tick({handY:1.16,shot:true});
      const raised=s.tick({handY:1.70,elapsed:0,shot:true});
      await s.end();
      return {still,raised};
    });
    validate(views.still,'mirror',true);validate(views.raised,'mirror-paw',true);
    assert.ok(views.raised.shot.motion.every(n=>n>12),'The reflected paw must move in both eyes');
    await until('ended');
    assert.equal(await page.evaluate(()=>lastScreen.room),6);

    // Exercise ordinary screen controls after leaving VR, via real pointer events.
    const paw=page.locator('[data-paw="0"] span');
    await paw.waitFor({state:'visible'});
    const before=await page.evaluate(()=>lastScreen.strokes);
    const box=await paw.boundingBox(),x0=box.x+box.width/2,y0=box.y+box.height/2;
    await page.mouse.click(360,220);
    await page.mouse.click(x0,y0);
    for(const key of ['q','e','w','Space'])await page.keyboard.press(key);
    await page.waitForFunction(n=>probe.reads>n,await page.evaluate(()=>probe.reads));
    assert.equal(await page.evaluate(()=>lastScreen.strokes),before,'No strokes from taps or keys');
    const size=page.viewportSize(),travel=.135*Math.min(size.width,size.height);
    await page.mouse.down();
    await page.mouse.move(x0,y0+travel,{steps:4});
    await page.mouse.move(x0,y0,{steps:4});
    await page.mouse.up();
    await page.waitForFunction(n=>probe.reads>n,await page.evaluate(()=>probe.reads));
    assert.equal(await page.evaluate(()=>lastScreen.strokes),before+1,'One stroke from a paw drag and recovery');

    assert.deepEqual(await page.evaluate(()=>probe.errors),[]);
    assert.deepEqual(issues,[]);
    console.log('XR smoke test PASSED');
  } catch(e) {
    console.error(await page.evaluate(()=>({states:probe.states,errors:probe.errors,tries:probe.tries,frames:probe.frames,reads:probe.reads,screen:window.lastScreen})).catch(()=>null));
    await page.screenshot({path:path.join(outdir,'error.png'),timeout:2500}).catch(()=>{});
    throw e;
  } finally {await browser.close()}
}
main().catch(e=>{console.error(e);process.exit(1)});
