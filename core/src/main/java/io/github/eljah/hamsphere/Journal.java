package io.github.eljah.hamsphere;

import static io.github.eljah.hamsphere.House.*;
import static java.lang.Math.*;

/** Hints describe mechanics and provenance. No objective coordinates or shortcuts are given to the HUD. */
final class Journal {
    private Journal(){}
    static String reason(Quest q,int id){
        if(id<0||id>=28)return "Тупик";
        if(q.status(id)>0)return q.status(id)==2?"Решено":"Открыто";
        if(hallId(id)){
            int n=0;
            for(int i=id-13;i<id-7;i++)if(q.house.complete(i))n++;
            return n<6?"Комнаты "+n+" / 6 и замки в конце коридора":"Нужен синий компас из прошлого крыла";
        }
        if(!q.house.unlocked(hall(id)))return "Нужно открыть крыло";
        Piece key=q.house.locks[id];
        if(key!=null&&!key.placed)return key.name+" · "+NAMES[key.origin];
        return id==26?"Все замки и пять комнат мансарды":"Замок в коридоре";
    }
    static String contents(Quest q,int id){
        if(id<0||id>=28||!q.house.areas[id].visited)return "";
        StringBuilder out=new StringBuilder();
        for(Piece p:q.house.pieces)if(p.room==id&&!p.placed){
            if(out.length()>0)out.append(" · ");
            out.append(p.name);
        }
        return out.toString();
    }
    static String destination(Piece p){
        if(p.kind==PAD)return "кольцо со стрелками у подъёма";
        if(p.door>=0)return "замок №"+(1+p.door%7)+" · "+NAMES[p.dest];
        if(p.origin==p.dest)return "гнездо того же цвета";
        if(hallId(p.origin))return "начало следующего коридора";
        if(hallId(p.dest))return "торец · "+NAMES[p.dest];
        return NAMES[p.dest];
    }
    static String melody(String code){
        StringBuilder out=new StringBuilder();
        for(int i=0;i<code.length();i++){
            if(i>0)out.append(" – ");
            out.append(new String[]{"К","С","Ж"}[code.charAt(i)-'0']);
        }
        return out.toString();
    }
    static String climb(Area a){
        if(a.pad!=null){
            if(!a.pad.placed)return "Подкати трамплин в кольцо у высокой опоры. Боковой курок удерживает его на повороте.";
            if(!a.reached)return "С центра трамплина прыгни по стрелке. На каждой опоре делай новый круг лапами.";
        }
        switch(a.kind){
            case TRAIN:return a.powered()?"Дождись вагона внизу. На верхней станции прыгни с него на полку.":"Запитай поезд грузом. Ищи "+a.drive.name+" и гнездо с шестернёй.";
            case SPRING:return a.powered()?"С середины доски сделай полный оборот к полке. Противовес усилит прыжок.":"Дотолкай противовес до оранжевой чаши. Он взведёт доску.";
            case STAIR:return "Встань за один прыжок от ступени. Сделай полный круг обеими лапами и затормози на краю.";
            case BRIDGE:return "Прыгай с опоры на опору, разворачиваясь на площадках. С разбега прыжок длиннее.";
            case RAMP:return "Разгони шар на наклонной доске. С плоской верхушки прыгни по диагонали.";
            case CLOSET:return "По коробкам поднимись на шкаф. Повернись к двери и прыгни с правого края, мимо коробок.";
            default:return "";
        }
    }
    static void update(Quest q){
        Area a=q.area;int id=q.room;House home=q.house;
        q.toyX=100;q.toyZ=100;q.nearby="";
        float best=100;Piece closest=null;
        for(int j=0;j<q.count;j++){
            Piece p=q.active[j];if(p.placed)continue;
            float d=q.distance(p.x,p.z)+abs(p.y-q.y)*.5f;
            if(d<best){best=d;closest=p;}
        }
        if(closest!=null){
            if(closest.y<.20f){q.toyX=closest.x;q.toyZ=closest.z;}
            if(best<.74f)q.nearby=closest.name+" → "+destination(closest);
        }
        if(q.nearby.isEmpty()&&q.danger.animal==Dangers.DOG&&q.distance(q.petX,q.petZ)<.74f)
            q.nearby="Барни ищет след груза для другой комнаты";
        if(q.nearby.isEmpty()&&q.danger.animal==Dangers.RABBIT&&q.distance(q.petX,q.petZ)<.72f)
            q.nearby="Кролик показывает, куда прыгать";
        if(q.won){q.objective="Свобода!";q.clue=q.detail="";return;}
        if(q.free){q.objective="Уйди от кота в норку";q.clue="Смотри вдоль плинтуса у двери.";q.detail="Пустой шар остался у шкафа.";return;}
        if(hallId(id)){
            q.objective=TITLES[id]+" · "+a.done()+" / "+a.sockets.size();
            q.clue="Номер на грузе указывает дверь. Два замка в дальнем торце открывают проход после решения всех комнат.";
            if(id==27)q.clue="Для спальни открой пять комнат мансарды, закати перламутр в торцевое гнездо и доставь компас.";
            q.clue+=" Зеркало между дверями № 2 и № 4.";
            q.detail="В коридоре кот. Крадись одиночными толчками, ускоряйся, когда он услышит шум.";
            for(Piece p:a.sockets)if(!p.placed&&q.status(p.origin)>0){
                q.detail=p.name+" · "+NAMES[p.room]+" → "+destination(p);break;
            }
            for(int i=id-6;i<id;i++){
                if(q.distance(side(i)*2.5f,doorZ(i))<1.48f&&q.nearby.isEmpty())
                    q.nearby="№"+(i%7+1)+" "+NAMES[i]+" · "+reason(q,i);
            }
            if(q.z< -8.5f&&id<27)q.nearby=NAMES[id+7]+" · "+reason(q,id+7);
            return;
        }
        for(int i=0;i<28;i++){
            if(riddleSource(i)!=id||q.distance(riddleX(i),-3.45f)>.81f)continue;
            if(!q.known[i]){
                q.known[i]=true;q.dirty=true;q.say("Записан шифр · "+NAMES[i],Quest.FOUND);
            }
            q.nearby=NAMES[i]+" · "+melody(CODES[i]);
        }
        q.objective=TITLES[id]+" · "+a.done()+" / "+a.sockets.size();
        q.clue=climb(a);
        q.detail="Груз и гнездо совпадают по цвету и форме. Звезда отмечает верхнюю площадку.";
        Piece need=null;
        for(Piece p:a.sockets)if(!p.placed){need=p;break;}
        if(need!=null){
            q.detail=need.origin==id?need.name+" · "+COLORS_RU[need.kind]+" груз в этой комнате. Совмести с гнездом.":
                "Найди груз «"+need.name+"» в локации «"+NAMES[need.room]+"». Протолкни его через двери сюда.";
            if(id==0&&need==a.drive)q.clue="Направь красный мяч к красной чаше. Удерживай его боковым курком или клавишей G, пока поворачиваешь.";
        }else if(!a.reached){
            q.objective=a.pad!=null&&!a.pad.placed?"Установи трамплин":"Доберись до звезды";
        }else if(!a.tuned()){
            q.objective="Напольный замок · "+a.notes+" / "+a.code.length();
            q.clue=q.known[id]?"Код "+melody(a.code)+". К — красный, С — синий, Ж — жёлтый.":
                "Табличка с точками спрятана в локации «"+NAMES[riddleSource(id)]+"». Подкатись к ней, чтобы запомнить код.";
            q.detail="Проедь по клавишам в порядке точек слева направо. Неверный цвет сбрасывает мелодию.";
        }else if(a.export!=null&&!a.export.placed){
            Piece p=a.export;q.objective="Вывези груз · "+p.name;
            q.clue="Сдвинь его с полки. Толкай к двери у входа и дальше по коридору.";
            q.detail=NAMES[p.room]+" → "+destination(p);
        }else if(id==26){
            q.objective="Прыгай со шкафа на пол";
            q.detail="Упади с высоты двух метров. Зацепишь коробку — придётся подниматься снова.";
        }else{
            q.objective="Механизм собран";
            q.clue="Возвращайся через входную дверь. Осмотри коридор и журнал.";
            q.detail="В этой комнате ещё могут оставаться грузы для других замков.";
        }
        if(!a.tuned()&&(need!=null||!a.reached)){
            q.detail+=q.known[id]?" Шифр "+melody(a.code)+".":" Шифр спрятан в локации «"+NAMES[riddleSource(id)]+"».";
        }
    }
}
