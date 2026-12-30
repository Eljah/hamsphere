'use strict';
const by=id=>document.getElementById(id);
const send=(...args)=>window.inputGame?.(...args);
const set=(id,text)=>{if(by(id).textContent!==text) by(id).textContent=text};
let held=new Set(),drag=null,ready=false,won=false,paused=false,lastLoot=-1;
const touch=matchMedia('(pointer:coarse)').matches;
const keys={KeyQ:0,KeyE:1,Space:2,KeyW:2,Enter:3,KeyC:7,KeyM:8,KeyR:9,Escape:6,KeyP:6};
const motion=['KeyA','KeyD','KeyS','ArrowUp','ArrowDown','ArrowRight','ArrowLeft'];
function axes(){
  send(4, +(held.has('KeyD')||held.has('ArrowRight')) - +(held.has('KeyA')||held.has('ArrowLeft')),
    +held.has('ArrowUp')-held.has('ArrowDown'));
  send(5,+held.has('KeyS'));
}
async function full(){
  if(document.fullscreenElement)await document.exitFullscreen();
  else if(document.fullscreenEnabled)await document.documentElement.requestFullscreen();
}
by('expand').onclick=full;
if(!document.fullscreenEnabled) by('expand').hidden=true;
by('audio').onclick=()=>send(8);
by('resume').onclick=()=>send(won?10:6);
document.querySelectorAll('[data-cmd]').forEach(btn=>{
 const action=+btn.dataset.cmd;
 const go=()=>{send(action);btn.blur()};
 if(action<2)btn.onpointerdown=e=>{e.preventDefault();go()};
 else btn.onclick=go;
});
window.addEventListener('keydown',e=>{
  const code=e.code;
  if(!(code in keys)&&!motion.includes(code)&&code!=='KeyF')return;
  if(e.ctrlKey||e.metaKey||e.altKey)return;
  e.preventDefault();
  if(e.repeat||held.has(code))return;
  held.add(code);
  if(code==='KeyF'){full();return;}
  if(paused&&code==='Enter'){send(6);return;}
  if(motion.includes(code))axes();else send(keys[code]);
},true);
window.addEventListener('keyup',e=>{held.delete(e.code);if(motion.includes(e.code))axes()},true);
window.addEventListener('blur',()=>{held.clear();axes();drag=null;});
document.addEventListener('visibilitychange',()=>{if(document.hidden&&ready&&!paused&&!won)send(6)});
document.addEventListener('contextmenu',e=>e.preventDefault());
document.addEventListener('pointerdown',e=>{
 if(e.target.tagName!=='CANVAS'||paused||won)return;
 drag={id:e.pointerId,x:e.clientX,y:e.clientY,dist:0,button:e.button};
 e.target.setPointerCapture(e.pointerId);
},true);
document.addEventListener('pointermove',e=>{
 if(!drag||drag.id!==e.pointerId)return;
 let dx=e.clientX-drag.x,dy=e.clientY-drag.y;
 drag.x=e.clientX;drag.y=e.clientY;drag.dist+=Math.abs(dx)+Math.abs(dy);
 if(drag.dist>3)send(11,dx*3.2/innerHeight,-dy*2.4/innerHeight);
},true);
document.addEventListener('pointerup',e=>{
 if(!drag||drag.id!==e.pointerId)return;
 if(drag.dist<7)send(e.pointerType==='mouse'?(drag.button===2?1:0):(e.clientX<innerWidth/2?0:1));
 drag=null;
},true);
document.addEventListener('pointercancel',()=>drag=null);
function failure(){
 if(!ready) set('loadtext','Не удалось запустить 3D. Проверь WebGL и обнови страницу.');
}
window.addEventListener('error',failure);
setTimeout(failure,45000);
window.paintGame=(room,name,stage,task,use,msg,loot,note,win,pause,spin,angle,dist,x,y,visible,taps,misses,sound,l,r)=>{
 if(!ready){ready=true;by('loader').hidden=true;by('hud').hidden=false;}
 won=win;paused=pause;
 by('hud').hidden=won||paused;
 by('modal').hidden=!won&&!paused;
 const chapter=name+'  ·  '+(room+1)+' / 5';
 if(won||paused){
   set('chapter',chapter);set('title',won?'Свобода!':'Пауза');
   by('manual').hidden=by('again').hidden=won;
   by('stats').hidden=!won;
   if(won)set('stats','Кот остался у пустого шара. Взмахов лапками за сеанс — '+taps+'. Погонь — '+(misses+1)+'.');
   set('resume',won?'Сыграть ещё':'Продолжить');
   set('spin','Вращение мира на спусках  ·  '+(spin?'Вкл':'Выкл'));
   return;
 }
 set('room',name);set('objective',task);
 Array.from(by('progress').children).forEach((el,i)=>el.classList.toggle('active',i<=room));
 let song=room===3&&stage===1;
 by('song').hidden=!song;
 if(song)Array.from(by('song').children).forEach((el,i)=>{
   el.className=i===note?'next':i<note?'done':'';
   if(touch)el.textContent=i===0||i===3?'Л':'П';
 });
 by('use').hidden=!use;
 by('use').querySelector('span').textContent=use;
 by('toast').hidden=!msg||song||!!use;
 set('toast',msg);
 by('audio').querySelector('use').setAttribute('href',sound?'#sound':'#mute');
 if(loot!==lastLoot){
   by('loot').replaceChildren();lastLoot=loot;
   ['Ключ','Лента','Бубенчик','Перо'].forEach((text,i)=>{
     if(loot&(1<<i)){const item=document.createElement('b');item.textContent=text;by('loot').append(item);}
   });
 }
 const d=dist.toFixed(1).replace('.',',')+' м';
 const show=visible&&y>.23&&dist>.39;
 const idle=!!use||song||dist<.14;
 by('marker').hidden=!show||idle;
 by('guide').hidden=show||idle;
 if(show){
   by('marker').style.left=x*100+'%';by('marker').style.top=y*100+'%';
   set('distance',d);
 }else{
   by('guide').querySelector('svg').style.transform='rotate('+angle+'rad)';
   by('guide').querySelector('span').textContent=d;
 }
 by('ql').classList.toggle('down',l>.4);by('er').classList.toggle('down',r>.4);
};
