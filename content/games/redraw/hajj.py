from base import *
H={}; RK=('#A89882','#87775F','#C9BAA3'); WH=('#FFFFFF','#DCE3EC'); STN=('#B9BDC6','#989DA9','#D8DBE1')
def rockh(P,c=RK,cuts=(),lights=()): return shape(P,c[0],''.join(pa(d,c[1]) for d in cuts)+''.join(pa(d,c[2]) for d in lights))
def stone(x,y,w,c,d,l,rot=0): # a rounded pebble
    r=w/2; B=f'M{-r} {r*.16} C{-r*1.02} {-r*.5} {-r*.4} {-r*.8} {r*.1} {-r*.76} C{r*.7} {-r*.72} {r*1.04} {-r*.3} {r} {r*.2} C{r*.94} {r*.66} {r*.3} {r*.76} {-r*.2} {r*.72} C{-r*.7} {r*.7} {-r*.98} {r*.5} {-r} {r*.16} Z'
    return g(shape(B,c,pa(f'M{-r*1.1} {-r} L{-r*.7} {-r*.2} Q{-r*.3} {r*.46} {r*1.1} {r*.3} V{r} H{-r*1.1} Z',d,.85)+el(r*.26,-r*.42,r*.42,r*.17,l,8)),x,y,1,rot)
def d_kaaba(): return sh(200,256,428)+rr(58,404,396,24,8,'#FFFFFF')+rr(58,416,396,12,6,'#D9DEE6')+g(kaaba(330),256,398)
H['kaaba']=tile(d_kaaba(),'#F6E3BD','#FDF1D8',('#EFE8DA','#DCD2BE'))
def cloth(x,y,w,h,k=1): # a folded cloth, seen from the front
    s=rr(x,y,w,h,h*.3,WH[1])+rr(x,y-h*.1,w,h*.8,h*.28,WH[0])
    return s+ln(f'M{x+h*.3} {y+h*.24} H{x+w-h*.2} M{x+h*.3} {y+h*.5} H{x+w-h*.2}','#C9D3DF',4.5)+rr(x,y-h*.1,w*.13,h,h*.28,'#EAEFF5')
def d_ihram():
    s=sh(176,256,432)+rr(74,398,364,30,10,'#A8703F')+rr(74,398,90,30,10,'#8A5630')
    s+=cloth(92,330,328,72)+cloth(102,262,308,70)+cloth(112,196,288,68)
    s+=pa('M178 184 C196 144 300 130 352 152 C384 166 392 200 372 214 C320 226 220 224 170 210 Q164 196 178 184 Z','#FFFFFF')+pa('M178 184 C196 144 250 138 280 140 Q224 164 222 216 Q190 214 170 210 Q164 196 178 184 Z','#E3E9F0')+ln('M236 172 Q296 150 352 168 M244 194 Q306 180 368 192','#C9D3DF',5)
    return s
H['ihram']=tile(g(d_ihram(),0,-6),'#BFDDEE','#D9ECF6',GR)
def d_zamzam():
    s=sh(120,250,440)+ln('M352 190 C432 184 440 330 336 344','#9CC7E4',28)+ln('M352 190 C426 186 432 324 338 340','#D3EAF7',12)
    P='M134 104 H372 L344 412 Q342 438 314 438 H192 Q164 438 162 412 Z'
    s+=pa(P,'#E6F4FC')+clip(P,pa('M120 186 Q190 170 256 186 T392 186 V450 H120 Z','#6BB9EA')+pa('M120 186 Q190 170 256 186 Q240 330 214 450 H120 Z','#4FA3DC',.55)+el(254,186,122,14,'#A9DDF5')+rr(160,398,190,50,20,'#4FA3DC',.6)+pa('M330 118 H350 L330 390 H316 Z','#FFFFFF',.75)+''.join(ci(x,y,r,'#D3EEFC',.9) for x,y,r in ((214,300,10),(258,250,8),(288,340,11),(236,372,7),(300,276,6))))
    s+=rr(122,92,262,24,12,'#FFFFFF')+rr(122,104,262,12,6,'#BFDDEE')
    return s
H['zamzam']=tile(g(d_zamzam(),4,-6),'#F6E3BD','#FDF1D8',GR)
def d_safa():
    s=pa('M-10 412 H522 V470 H-10 Z','#F0DCAE')+pa('M-10 436 Q130 414 256 432 T522 430 V462 Q380 446 256 464 T-10 462 Z','#FFF4DA')
    s+=rockh('M-10 428 C6 356 28 318 60 292 C76 250 104 214 134 206 C166 206 180 240 198 270 C224 306 238 360 246 428 Z',RK,('M-20 430 C20 330 80 280 126 204 L60 190 L-20 300 Z','M150 300 L176 346 L168 384 L190 430 L178 430 L152 388 L162 350 Z'),('M140 214 Q176 236 196 288 Q170 284 154 256 Z','M206 306 Q226 340 232 380 Q208 366 200 332 Z'))
    s+=rockh('M272 428 C280 370 300 330 324 304 C336 262 356 236 384 228 C414 232 428 262 446 286 C480 318 508 362 526 428 Z',RK,('M262 430 C300 330 340 280 378 224 L300 220 L250 340 Z','M404 300 L430 350 L420 386 L446 430 L434 430 L404 390 L416 352 Z'),('M390 236 Q424 256 442 302 Q414 298 402 272 Z','M456 318 Q484 344 494 386 Q466 372 456 344 Z'))
    s+=''.join(el(x,y,9,5,'#D9B878',8) for x,y in ((170,446),(204,440),(238,449),(272,442),(306,451),(340,443)))
    return s+''.join(stone(x,y,w,*RK) for x,y,w in ((232,418,30),(268,414,24),(60,478,26),(452,476,28)))
H['safa_marwah']=tile(g(d_safa(),0,-30),*SKY,GR)
def tentw(w,flag='#4FA872',op='#3E5C8A'):
    h=w*.92; s=ln(f'M0 {-h} V{-h*1.13}','#C48F2E',w*.03)+pa(f'M0 {-h*1.13} l{w*.16} {w*.045} l{-w*.16} {w*.05} Z',flag)
    s+=pa(f'M{-w*.42} {-h*.42} H{w*.42} V0 H{-w*.42} Z','#FBFCFE')+pa(f'M{-w*.42} {-h*.42} H{-w*.2} V0 H{-w*.42} Z','#D7DFEA')
    s+=pa(f'M0 {-h} Q{w*.1} {-h*.6} {w*.52} {-h*.4} H{-w*.52} Q{-w*.1} {-h*.6} 0 {-h} Z','#FFFFFF')+pa(f'M0 {-h} Q{-w*.1} {-h*.6} {-w*.52} {-h*.4} H{-w*.2} Q{-w*.03} {-h*.6} 0 {-h} Z','#DCE3EC')
    s+=''.join(pa(f'M{(-.52+i*.13)*w:.1f} {-h*.41:.1f} h{w*.13:.1f} q{-w*.02:.1f} {w*.075:.1f} {-w*.065:.1f} {w*.075:.1f} t{-w*.065:.1f} {-w*.075:.1f} Z',('#E9B949','#FFF3D6')[i%2]) for i in range(8))
    return s+pa(f'M0 {-h*.3} Q{-w*.03} {-h*.1} {-w*.14} 0 H{w*.14} Q{w*.03} {-h*.1} 0 {-h*.3} Z',op)
def d_mina():
    s=pa('M-10 300 Q80 200 170 262 Q260 180 350 250 Q440 200 530 290 V420 H-10 Z','#D8C4A0')+pa('M-10 330 Q100 250 230 300 Q360 240 530 330 V420 H-10 Z','#C9B28A')
    s+=''.join(g(tentw(w),x,y) for x,y,w in ((66,350,110),(170,344,104),(276,342,104),(382,346,108),(468,352,106)))+''.join(g(tentw(w),x,y) for x,y,w in ((112,404,164),(404,404,168)))
    return s+sh(150,256,448,.1)+g(tentw(236),256,448)
H['mina_tents']=tile(g(d_mina(),0,-8),*SKY,GR)
def d_arafat():
    s=rockh('M10 440 C30 392 60 360 98 338 C116 290 150 262 186 250 C206 220 232 204 262 204 C296 206 316 228 332 252 C370 270 396 300 412 336 C452 362 482 398 502 440 Z',RK,('M0 440 C80 340 200 270 250 200 H120 L0 330 Z','M176 320 L204 366 L190 400 L210 440 L196 440 L172 402 L188 368 Z','M352 330 L384 376 L372 404 L396 440 L382 440 L356 406 L368 378 Z'),('M276 212 Q316 230 336 270 Q300 266 284 244 Z','M346 272 Q388 292 404 334 Q366 326 350 300 Z','M422 352 Q462 378 478 420 Q438 406 424 382 Z','M206 262 Q236 270 240 296 Q212 296 200 280 Z'))
    s+=pa('M218 440 C250 408 330 404 312 372 C296 346 232 350 238 318 C242 292 272 290 256 250 H272 C292 292 262 296 262 318 C262 338 346 338 352 374 C356 408 300 412 290 440 Z','#F3E4C3')+pa('M218 440 C250 408 330 404 312 372 C326 404 262 410 240 440 Z M238 318 C242 292 272 290 256 250 H262 C278 290 248 296 246 322 Z','#D9C49A')
    s+=rr(222,196,80,20,6,WH[1])+rr(222,194,80,14,6,WH[0])+pa('M240 196 V92 Q240 74 262 66 Q284 74 284 92 V196 Z',WH[0])+pa('M240 196 V92 Q240 74 262 66 Q254 78 254 92 V196 Z',WH[1])
    return s+g(bush_(70),66,446)+g(bush_(56),452,450)
import things
def bush_(w): return things.bush(w,'sage')
H['arafat']=tile(g(d_arafat(),0,-14),*SKY,GR)
def d_pebbles():
    c1=('#A89882','#87775F','#CDBFA9'); c2=('#9AA0AC','#7C828F','#C2C7D0'); c3=('#C3A27A','#A0815A','#DFC6A3'); s=sh(190,256,424)
    return s+''.join(stone(x,y,w,*c,rot=a) for x,y,w,c,a in ((150,300,128,c2,-8),(268,282,136,c1,6),(376,306,120,c3,10),(108,372,120,c1,4),(224,376,142,c3,-6),(342,384,130,c2,4),(426,392,84,c1,-8)))
H['pebbles']=tile(g(d_pebbles(),0,-34),'#CFE6F6','#E6F3FB',GR)
def pil(x,y,w,h): # a stone pillar in its round wall
    s=el(x,y,w*1.2,w*.3,STN[1])+pa(f'M{x-w/2} {y} V{y-h+w*.3} Q{x-w/2} {y-h} {x} {y-h} Q{x+w/2} {y-h} {x+w/2} {y-h+w*.3} V{y} Z',STN[0])+pa(f'M{x-w/2} {y} V{y-h+w*.3} Q{x-w/2} {y-h} {x} {y-h} Q{x-w*.2} {y-h*.96} {x-w*.2} {y-h+w*.4} V{y} Z',STN[1])+rr(x+w*.22,y-h+w*.4,w*.1,h*.62,w*.05,STN[2])
    s+=''.join(ln(f'M{x-w*.46} {y-h*q} H{x+w*.46}',STN[1],3.5,.8) for q in (.24,.46,.68))
    B=f'M{x-w*1.2} {y} V{y+w*.34} A{w*1.2} {w*.34} 0 0 0 {x+w*1.2} {y+w*.34} V{y} A{w*1.2} {w*.3} 0 0 1 {x-w*1.2} {y} Z'
    s+=shape(B,'#E6D3AE',rr(x-w*1.3,y-9,w*.62,w,0,'#CBB48C'))+f'<path d="M{x-w*1.2} {y} A{w*1.2} {w*.3} 0 0 0 {x+w*1.2} {y}" fill="none" stroke="#F8EBCF" stroke-width="{w*.13}" stroke-linecap="round"/>'
    return s
def d_jamarat(): return sh(210,256,440)+pil(86,398,52,150)+pil(222,400,66,234)+pil(396,402,80,322)
H['jamarat']=tile(g(d_jamarat(),0,-6),*SKY,GR)
from zoo import Z
H['sheep']=tile(g(Z['sheep'],36,36,.86),'#D3ECC2','#E9F7DD',GRASS)
def d_sc():
    s=''
    for q in (-1,1):
        c,d,l=(('#5E8FD9','#4574BC','#9BBDF0') if q>0 else ('#4574BC','#38609E','#7FA6E8'))
        b=pa('M-17 0 L-24 -214 Q-22 -240 0 -262 L19 -12 Z','#C6CDD9' if q>0 else '#A3ACBB')+pa('M-24 -214 Q-22 -240 0 -262 L6 -180 L4 -4 L-8 -2 Z','#EDF1F6' if q>0 else '#C6CDD9')
        b+=pa('M-18 -8 H20 L30 70 H-4 Z',c)+f'<ellipse cx="38" cy="122" rx="46" ry="60" fill="none" stroke="{c}" stroke-width="27" transform="rotate(-14 38 122)"/><path d="M8 82 Q-14 130 16 170" fill="none" stroke="{d}" stroke-width="12" stroke-linecap="round"/><path d="M66 78 Q86 110 78 146" fill="none" stroke="{l}" stroke-width="7" stroke-linecap="round"/>'
        s+=g(b,256,262,1,-24 if q>0 else 0) if q>0 else g(g(b,0,0,1,-24),256,262,1,0,True)
    return s+ci(256,262,18,'#C48F2E')+ci(259,259,12,'#F2C75C')+rr(250,256,16,5,2,'#C48F2E')
H['scissors']=tile(sh(130,256,452,.1)+g(d_sc(),0,18,.98),'#F6E3BD','#FDF1D8',GR)
C={f'hajj/card_{n}':s for n,s in H.items()}
