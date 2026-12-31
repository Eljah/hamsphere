'use strict';
// Browser adapter only. Java owns the world, paws, gesture recognition and both eyes.
(() => {
 const mode='immersive-vr', xr=navigator.xr;
 let gl,game,current=null,probe=0;
 const status=(state,message)=>window.hamVRStatus(state,message);
 const scopeOK=()=>window.isSecureContext && xr && typeof xr.requestSession==='function' &&
     typeof window.XRWebGLLayer==='function';

 async function check(){
   if(current)return;
   const id=++probe;
   if(!scopeOK()){
     status('unsupported',!window.isSecureContext?'Для VR открой игру по HTTPS в браузере шлема.':'');
     return;
   }
   try{
     const supported=!xr.isSessionSupported||await xr.isSessionSupported(mode);
     if(id===probe&&!current)status(supported?'ready':'unsupported');
   }catch(e){
     if(id===probe&&!current)status('unsupported','Браузер не дал проверить доступ к шлему. Открой игру в отдельной вкладке и проверь разрешения сайта.');
   }
 }

 function copyPose(out,pose){
   if(!pose){out[7]=0;return;}
   const p=pose.position,q=pose.orientation;
   out[0]=p.x;out[1]=p.y;out[2]=p.z;
   out[3]=q.x;out[4]=q.y;out[5]=q.z;out[6]=q.w;out[7]=1;
 }
 const down=(pad,i)=>{
   const b=pad?.buttons[i];
   return b&&(b.pressed||b.value>.55);
 };
 // Trigger and face buttons are edge-driven. Grip and stick click are independent holds.
 const L=1,R=2,GRAB=4,BOOK=8,RESET=16,ROLL=32,EXIT=64,BRAKE=128;
 function controllers(run,frame,focused){
   let buttons=0,steer=0;
   game.left[7]=game.right[7]=0;
   for(const source of run.session.inputSources){
     const right=source.handedness==='right';
     if(!right&&source.handedness!=='left')continue;
     let hand=source.gripSpace&&frame.getPose(source.gripSpace,run.space);
     if(!hand&&source.targetRaySpace)hand=frame.getPose(source.targetRaySpace,run.space);
     if(!focused){run.previous.delete(source);continue;}
     if(hand)copyPose(right?game.right:game.left,hand.transform);
     const pad=source.gamepad;
     if(!pad||pad.connected===false){run.previous.delete(source);continue;}
     // A head turn may hide the hand from the cameras while its buttons still report.
     if(down(pad,1))buttons|=GRAB;
     if(down(pad,3))buttons|=BRAKE;
     if(!hand){run.previous.delete(source);continue;}
     let mask=0;
     if(down(pad,0))mask|=right?R:L;
     if(down(pad,4))mask|=right?BOOK:ROLL;
     if(down(pad,5))mask|=right?RESET:EXIT;
     // Ignore the trigger used to select the entry button, also on reconnect.
     if(run.previous.has(source))buttons|=mask&~run.previous.get(source);
     run.previous.set(source,mask);
     if(right){
       const x=pad.axes.length>=4?pad.axes[2]:pad.axes[0];
       if(Math.abs(x)>.18)steer=Math.max(-1,Math.min(1,x));
     }
   }
   run.steer=steer;
   return buttons;
 }

 function resetInput(run){
   run.previous.clear();
   run.time=null;
   if(run.started)game.recenter();
 }

 function render(run,time,frame){
   const {session,layer,space}=run;
   if(current!==run||run.stopping)return;
   const focused=!session.visibilityState||session.visibilityState==='visible';
   const pose=frame.getViewerPose(space);
   if(!pose){resetInput(run);return;}
   const dt=focused&&run.time!==null?Math.min(.10,Math.max(0,(time-run.time)/1000)):0;
   run.time=focused?time:null;
   copyPose(game.head,pose.transform);
   const buttons=controllers(run,frame,focused);
   if(buttons&EXIT){exit();return;}
   const tracking=game.left[7]||game.right[7];
   if(!tracking&&run.tracking)resetInput(run);
   run.tracking=tracking;
   // prepare() may render a shadow map into its own FBO. Update the world exactly once.
   gl.disable(gl.SCISSOR_TEST);
   game.update(tracking?dt:0,buttons,run.steer);
   gl.bindFramebuffer(gl.FRAMEBUFFER,layer.framebuffer);
   gl.enable(gl.SCISSOR_TEST);
   try{
     for(const view of pose.views){
       const vp=layer.getViewport(view);
       if(!vp||!vp.width||!vp.height)continue;
       copyPose(game.eye,view.transform);
       for(let i=0;i<16;i++)game.projection[i]=view.projectionMatrix[i];
       // glClear ignores glViewport. Clip both the scene clear and the paw depth clear.
       gl.scissor(vp.x,vp.y,vp.width,vp.height);
       game.draw(vp.x,vp.y,vp.width,vp.height,view.eye==='left');
     }
   }finally{
     gl.disable(gl.SCISSOR_TEST);
     gl.bindFramebuffer(gl.FRAMEBUFFER,null);
     gl.viewport(0,0,gl.drawingBufferWidth,gl.drawingBufferHeight);
   }
 }

 function describe(error){
   switch(error.name){
     case 'SecurityError':case 'NotAllowedError':
       return 'Браузер не разрешил вход. Разреши сайту доступ к VR и повтори попытку.';
     case 'NotSupportedError':
       return 'Шлем недоступен. Открой страницу в браузере шлема или подключи гарнитуру к компьютеру.';
     case 'InvalidStateError':
       return 'Заверши другой сеанс VR и попробуй снова.';
     default:return 'Не удалось запустить WebXR. Попробуй войти снова или продолжи на экране.';
   }
 }
 function finish(run){
   if(current!==run)return;
   current=null;
   if(run.started)game.mode(false);
   if(run.error)status('error',describe(run.error));
   else status('ended');
 }
 async function exit(error){
   const run=current;
   if(!run||run.stopping)return;
   run.stopping=true;
   if(error){run.error=error;console.warn('HamSphere WebXR',error);}
   try{
     if(run.session)await run.session.end();
   }catch(e){console.warn('HamSphere WebXR end',e);}
   finally{finish(run);}
 }
 async function enter(){
   if(current||!game||!scopeOK())return;
   ++probe;
   const run=current={previous:new Map(),time:null,started:false,stopping:false};
   try{
     // requestSession must be made within the button's user activation.
     const request=xr.requestSession(mode);
     status('starting');
     const session=await request;
     if(current!==run){await session.end();return;}
     run.session=session;
     session.addEventListener('end',()=>finish(run),{once:true});
     session.addEventListener('visibilitychange',()=>resetInput(run));
     session.addEventListener('inputsourceschange',()=>run.previous.clear());
     if(!gl.getContextAttributes()?.xrCompatible&&gl.makeXRCompatible)await gl.makeXRCompatible();
     if(current!==run)return;
     const space=await session.requestReferenceSpace('local');
     if(current!==run)return;
     run.space=space;
     space.addEventListener('reset',()=>resetInput(run));
     const layer=run.layer=new XRWebGLLayer(session,gl,{
        alpha:false,antialias:true,depth:true,stencil:false,framebufferScaleFactor:.85
     });
     session.updateRenderState({baseLayer:layer,depthNear:.005,depthFar:52});
     game.mode(true);run.started=true;
     status('active');
     const tick=(time,frame)=>{
       if(run!==current||run.stopping)return;
       try{
         render(run,time,frame);
         if(run===current&&!run.stopping)session.requestAnimationFrame(tick);
       }catch(e){exit(e);}
     };
     session.requestAnimationFrame(tick);
   }catch(e){if(current===run)await exit(e);}
 }
 function attach(context,bridge){
   gl=context;game=bridge;
   xr?.addEventListener?.('devicechange',check);
   window.addEventListener('pagehide',()=>exit());
   check();
 }
 window.hamVR={attach,enter,exit:()=>exit()};
})();
