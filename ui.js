'use strict';
(() => {
const by=id=>document.getElementById(id);
const send=(...args)=>window.inputGame?.(...args);
const set=(id,value)=>{
 const text=String(value??'');
 if(by(id).textContent!==text)by(id).textContent=text;
};
const symbol=type=>{
 const svg=document.createElementNS('http://www.w3.org/2000/svg','svg');
 const use=document.createElementNS(svg.namespaceURI,'use');
 use.setAttribute('href','#'+type);
 svg.append(use);return svg;
};
const time=seconds=>{
 const h=Math.floor(seconds/3600),m=Math.floor(seconds/60)%60,s=Math.floor(seconds)%60;
 const pad=n=>String(n).padStart(2,'0');
 return (h?h+':':'')+pad(m)+':'+pad(s);
};
const held=new Set(), rooms=[], levels=['I','II','III','IV'];
const arrows=['ArrowUp','ArrowRight','ArrowDown','ArrowLeft'];
const motion=['KeyA','KeyD','KeyS','KeyG',...arrows];
const keys={KeyQ:0,KeyE:1,Space:2,KeyW:2,KeyJ:3,Tab:3,KeyC:7,KeyM:8,KeyR:9,Escape:6,KeyP:6};
const gripTouches=new Set(),brakeTouches=new Set();
let now,drag,gripping=false,wing=0,selection=0;
const vrDialog=by('vrDialog'),vrButton=by('vrButton'),vrEnter=by('vrEnter'),vrScreen=by('vrScreen');
let vrState='checking',offeredVR=false;
window.hamVRPrompt=false;
const inVR=()=>vrState==='starting'||vrState==='active';
const playing=()=>now&&!window.hamVRPrompt&&!inVR()&&!now.journal&&!now.paused&&!now.won;
function axes(){
 send(4, +(held.has('KeyD')||held.has('ArrowRight')) - +(held.has('KeyA')||held.has('ArrowLeft')),
   +held.has('ArrowUp')-held.has('ArrowDown'));
 const braking=held.has('KeyS')||brakeTouches.size>0;
 by('brake').classList.toggle('down',braking);
 send(5,+braking);
 const squeeze=held.has('KeyG')||gripTouches.size>0;
 if(squeeze!==gripping){
   gripping=squeeze;
   by('grabKey').classList.toggle('down',squeeze);
   by('grab').classList.toggle('down',squeeze);
   by('grab').setAttribute('aria-pressed',String(squeeze));
   send(17,+squeeze);
 }
}
function cancel(){
 held.clear();gripTouches.clear();brakeTouches.clear();
 drag=null;by('trail').setAttribute('hidden','');
 axes();send(16);
}
async function full(){
 if(document.fullscreenElement)await document.exitFullscreen();
 else if(document.fullscreenEnabled)await document.documentElement.requestFullscreen();
}
function act(cmd){
 if(cmd===3||cmd===6||cmd===9||cmd===10)cancel();
 send(cmd);
}
// The headset needs a user gesture. Request the session within the click handler.
function showVR(){
 if(!now||vrDialog.open||vrState==='active')return;
 window.hamVRPrompt=true;
 offeredVR=true;
 cancel();
 vrDialog.hidden=false;
 vrDialog.showModal();
 if(vrEnter.hidden)vrScreen.focus();
}
function closeVR(){
 window.hamVRPrompt=false;
 if(vrDialog.open)vrDialog.close();
 vrDialog.hidden=true;
}
function enterVR(){
 if(inVR())return;
 if(vrState==='checking'||vrState==='unsupported'){showVR();return;}
 try{
   window.hamVR.enter();
 }catch(e){
   window.hamVRStatus('error','Не удалось войти в VR. Проверь разрешение браузера на доступ к шлему и попробуй ещё раз.');
 }
}
function offerVR(){
 if(!offeredVR&&playing()&&(vrState==='ready'||vrState==='error'))showVR();
}
window.hamVRStatus=(state,message)=>{
 vrState=state;
 document.body.dataset.xr=state;
 const waiting=state==='checking'||state==='starting',supported=state!=='unsupported'&&state!=='checking';
 vrButton.title=supported?'Войти в VR':'Как играть в VR';
 vrButton.setAttribute('aria-label',vrButton.title);
 vrButton.setAttribute('aria-haspopup',supported?'false':'dialog');
 by('vrExit').hidden=state!=='active';
 if(state==='active'||state==='ended')closeVR();
 if(state==='active'){
   by('hud').hidden=by('modal').hidden=by('journal').hidden=true;
   return;
 }
 set('vrEyebrow',supported?'WebXR · Без установки':'WebXR');
 set('vrTitle',supported?'HamSphere VR':'Игра в шлеме');
 const hint={
   checking:'Проверяем, доступен ли режим VR в этом браузере…',
   unsupported:'Здесь режим VR недоступен. Открой эту же страницу в браузере шлема с поддержкой WebXR. Например, в Meta Quest Browser.',
   starting:'Разреши браузеру запустить VR, если он попросит подтверждение.',
   error:'Не удалось войти в VR. Проверь разрешения браузера и повтори попытку.'
 };
 set('vrMessage',message||hint[state]||'');
 by('vrTips').hidden=!supported||waiting||state==='error';
 vrEnter.hidden=!supported;
 vrEnter.disabled=vrScreen.disabled=state==='starting';
 vrEnter.querySelector('span').textContent=state==='starting'?'Подключение…':state==='error'?'Повторить вход':'Войти в VR';
 if(state==='starting'||state==='error'){
   if(vrDialog.open)cancel();else showVR();
   if(state==='error')vrEnter.focus();
 }else offerVR();
};
vrDialog.oncancel=e=>{e.preventDefault();if(!inVR())closeVR();};
vrScreen.onclick=closeVR;
vrButton.onclick=vrEnter.onclick=enterVR;
by('vrExit').onclick=()=>window.hamVR.exit();
window.hamVRStatus('checking');

by('expand').onclick=full;
if(!document.fullscreenEnabled)by('expand').hidden=true;
by('audio').onclick=()=>send(8);
by('resume').onclick=()=>act(now.won?10:6);
by('newGame').onclick=()=>{by('confirm').hidden=false;by('again').hidden=true};
by('cancel').onclick=()=>{by('confirm').hidden=true;by('again').hidden=false};
by('locate').onclick=()=>showRoom(now.room,true);
document.querySelectorAll('[data-cmd]').forEach(btn=>btn.onclick=()=>{
 act(+btn.dataset.cmd);btn.blur();
});
document.querySelectorAll('[data-paw]').forEach(btn=>btn.onpointerdown=e=>{
 e.preventDefault();send(+btn.dataset.paw);
});
// Each contact owns its own hold. Turning, braking and alternating paws
// remain usable while another finger keeps the object in front of the ball.
function holdButton(btn,pointers){
 btn.onpointerdown=e=>{
   if(!playing())return;
   e.preventDefault();btn.setPointerCapture(e.pointerId);
   pointers.add(e.pointerId);axes();
 };
 btn.onlostpointercapture=btn.onpointercancel=btn.onpointerup=e=>{
   if(pointers.delete(e.pointerId))axes();
 };
}
holdButton(by('brake'),brakeTouches);
holdButton(by('grab'),gripTouches);

window.addEventListener('keydown',e=>{
 const code=e.code;
 if(!now||window.hamVRPrompt||inVR()||e.ctrlKey||e.metaKey||e.altKey)return;
 if(code==='Enter'&&now.paused&&document.activeElement===document.body){
   e.preventDefault();if(!e.repeat)act(6);return;
 }
 if(!(code in keys)&&!motion.includes(code)&&code!=='KeyF')return;
 if((now.paused||now.won)&&code==='Tab')return;
 if(e.target.closest?.('summary,button,a')&&code==='Space')return;
 e.preventDefault();
 if(e.repeat||held.has(code)||now.won)return;
 if(now.journal){
   if(code==='Escape'||code==='KeyJ'||code==='Tab')act(3);
   else if(code==='ArrowLeft'||code==='ArrowRight')openWing(wing+(code==='ArrowLeft'?-1:1));
   return;
 }
 if(code==='KeyF'){full();return;}
 if(now.paused&&!['Escape','KeyP','KeyC','KeyM','KeyR'].includes(code))return;
 if(e.shiftKey&&arrows.includes(code)){send(15,arrows.indexOf(code));return;}
 held.add(code);
 if(motion.includes(code))axes();else act(keys[code]);
},true);
window.addEventListener('keyup',e=>{
 if(held.delete(e.code)&&motion.includes(e.code))axes();
},true);
window.addEventListener('blur',()=>{if(!inVR())cancel()});
document.addEventListener('visibilitychange',()=>{if(document.hidden&&playing())act(6)});
document.addEventListener('contextmenu',e=>{if(e.target.tagName==='CANVAS')e.preventDefault()});

// Track actual points in units of the shorter viewport side. A loop never turns the view.
function drawPoint(e,start=false){
 const x=e.clientX,y=e.clientY;
 const d=Math.min(innerWidth,innerHeight);
 send(start?12:13,x/d,(innerHeight-y)/d);
 drag.points.push(Math.round(x)+','+Math.round(y));
 if(drag.points.length>256)drag.points.shift();
 by('trace').setAttribute('points',drag.points.join(' '));
}
document.addEventListener('pointerdown',e=>{
 if(!playing()||drag)return;
 const wheel=!!e.target.closest('#wheel');
 if(e.target.tagName!=='CANVAS'&&!wheel)return;
 const circle=wheel||e.button===2||e.shiftKey;
 drag={id:e.pointerId,x:e.clientX,y:e.clientY,dist:0,button:e.button,circle,points:[]};
 (wheel?by('wheel'):e.target).setPointerCapture(e.pointerId);
 if(circle){e.preventDefault();by('trail').removeAttribute('hidden');drawPoint(e,true);}
},true);
document.addEventListener('pointermove',e=>{
 if(!drag||drag.id!==e.pointerId)return;
 let dx=e.clientX-drag.x,dy=e.clientY-drag.y;
 drag.x=e.clientX;drag.y=e.clientY;drag.dist+=Math.abs(dx)+Math.abs(dy);
 if(drag.circle){
   const points=e.getCoalescedEvents?.();
   if(points?.length)for(const p of points)drawPoint(p);
   else drawPoint(e);
 }else if(drag.dist>3)send(11,dx*3.2/innerHeight,-dy*2.4/innerHeight);
},true);
document.addEventListener('pointerup',e=>{
 if(!drag||drag.id!==e.pointerId)return;
 if(drag.circle){drawPoint(e);send(14);by('trail').setAttribute('hidden','');}
 if(drag.dist<7&&!e.shiftKey&&!e.target.closest('#wheel'))
   send(e.pointerType==='mouse'?(drag.button===2?1:0):(e.clientX<innerWidth/2?0:1));
 drag=null;
},true);
document.addEventListener('pointercancel',e=>{
 if(drag?.id!==e.pointerId)return;
 drag=null;by('trail').setAttribute('hidden','');send(16);
});

// The notebook is a record of the doors, never a route or a way to teleport.
window.bookGame=(id,wing,name,status,reason,contents)=>{
 rooms[id]={wing,name,status,reason,contents};
};
function door(el,id,text){
 const item=rooms[id];
 el.hidden=!item;
 if(!item)return;
 const here=id===now.room;
 const type=here?'paw':['lock','door','tick'][item.status];
 const printed=(text||item.name).replace('Телевизионная','Телеви\u00adзионная')
   .replace('Художественная','Худо\u00adжествен\u00adная').replace('Аквариумная','Аква\u00adриумная')
   .replace('Музыкальный','Музы\u00adкальный').replace('Обсерватория','Обсер\u00adватория')
   .replace('Гардеробная','Гарде\u00adробная');
 const icon=symbol(type);
 if(id%7===6)el.replaceChildren(icon,document.createTextNode(printed));
 else {
   const number=document.createElement('span');
   number.className='doorNumber';
   number.append(String(1+id%7),icon);
   el.replaceChildren(number,document.createTextNode(printed));
 }
 el.classList.toggle('here',here);
 el.dataset.status=item.status;
 el.dataset.id=id;
 el.setAttribute('aria-pressed',id===selection);
 el.title=(here?'Ты здесь. ':'')+(['Заперто','Открыто','Решено'][item.status]);
 el.onclick=()=>showRoom(id,true);
}
function showRoom(id,scroll=false){
 const item=rooms[id];if(!item)return;
 selection=id;
 const here=id===now.room, hallway=id%7===6;
 wing=Math.floor(id/7);
 const first=wing*7;
 set('mapTitle',item.wing);
 by('tabs').replaceChildren();
 levels.forEach((name,i)=>{
   const btn=document.createElement('button');
   btn.textContent=name;btn.title=rooms[i*7].wing;
   btn.setAttribute('aria-pressed',String(i===wing));
   btn.onclick=()=>openWing(i);
   by('tabs').append(btn);
 });
 door(by('out'),first+13,rooms[first+13]?.wing);
 door(by('back'),first-1,rooms[first-1]?.wing);
 by('map').replaceChildren();
 for(const slot of [4,5,2,3,0,1,6]){
   const el=document.createElement('button');
   el.className=slot===6?'hall':'cell';
   door(el,first+slot,slot===6?'Коридор':null);
   by('map').append(el);
 }
 set('noteTitle',hallway?item.name:(id%7+1)+' · '+item.name);
 set('noteState',(here?'Ты здесь   ·   ':'')+['Дверь заперта','Открыто','Решено'][item.status]);
 by('noteState').dataset.status=item.status;
 set('objective',here?now.objective:item.status===0?item.reason:'');
 const hint=here?now.clue:
   item.status===0?'Посмотри, какие комнаты уже открыты. Нужные вещи могут лежать в другом крыле.':
   hallway?'В коридор можно вернуться через дверь, в которую ты вошёл.':
   item.status===2?'Механизм уже сработал. Сюда можно вернуться за оставшимися вещами.':
   'Загляни сюда из коридора. Веди груз шаром. Удерживай его на поворотах и отпусти у гнезда.';
 set('clue',hint);
 set('items',item.contents);set('detail',here?now.detail:'');
 by('tipFold').hidden=!here||!now.detail;
 by('supply').hidden=!item.contents;
 by('supply').open=by('tipFold').open=false;
 by('locate').style.visibility=here?'hidden':'visible';
 if(scroll&&innerWidth<=720)document.querySelector('.notes').scrollIntoView({block:'start'});
}
function openWing(index){
 if(index>=0&&index<4)showRoom(Math.floor(now.room/7)===index?now.room:index*7+6);
}
function failure(){
 if(!now)set('loadtext','Не удалось запустить 3D. Проверь WebGL и обнови страницу.');
}
window.addEventListener('error',failure);
setTimeout(failure,45000);
window.paintGame=s=>{
 const prev=now;now=s;
 if(!prev)by('loader').hidden=true;
 if(vrState==='active')return;
 if(!offeredVR)offerVR();
 const modal=s.won||s.paused;
 by('hud').hidden=modal||s.journal;
 by('journal').hidden=!s.journal;
 by('modal').hidden=!modal;
 if(s.journal){
   if(!prev?.journal){showRoom(s.room);by('journal').scrollTop=0;}
   return;
 }
 if(modal){
   if(!prev?.paused&&!prev?.won){by('confirm').hidden=true;by('modal').scrollTop=0;}
   set('chapter',s.wing+'  ·  '+s.name);
   set('title',s.won?'Свобода!':'Пауза');
   by('manual').hidden=s.won;by('again').hidden=s.won||!by('confirm').hidden;
   by('stats').hidden=!s.won;
   if(s.won)set('stats','Ты вырвался из шара и ушёл от кота! Время '+time(s.clock)+'. Решено комнат — '+s.cleared+'. Прыжков — '+s.jumps+'. Ударов кота — '+s.misses+'.');
   set('resume',s.won?'Сыграть ещё':'Продолжить');
   set('spin','Вращение мира на спусках  ·  '+(s.rolling?'Вкл':'Выкл'));
   return;
 }
 set('room',s.name);set('wing',s.wing);by('done').toggleAttribute('hidden',s.status!==2);
 set('time',time(s.clock));set('count',s.cleared+' / 24');set('hits',s.misses);
 by('alert').classList.toggle('danger',s.alert>.5);
 const carrying=s.holding&&!!s.nearby;
 by('toast').hidden=!s.message||carrying;set('toast',s.message);
 by('near').hidden=!s.nearby||(!carrying&&!!s.message);set('near',s.nearby);
 by('near').classList.toggle('carrying',!!carrying);
 by('controls').classList.toggle('rest',s.strokes>12&&!gripping);
 if(by('audio').querySelector('use').getAttribute('href')!==(s.sound?'#sound':'#mute'))by('audio').querySelector('use').setAttribute('href',s.sound?'#sound':'#mute');
 by('ql').classList.toggle('down',s.left>.4);by('er').classList.toggle('down',s.right>.4);
 const amount=Math.min(1,Math.max(s.wheelL,s.wheelR));
 by('wind').hidden=!(drag?.circle||amount>.01);
 if(!by('wind').hidden){
   by('arc').style.strokeDashoffset=100-100*amount;
   by('wind').classList.toggle('charged',amount>=1);
   set('rotation',Math.round(amount*360)+'°');
 }
};
})();
