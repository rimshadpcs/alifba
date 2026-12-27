from things import *
import sys
A={}; rnd=random.Random(8)
def sh(w=170,y=476,cx=256): return el(cx,y,w,15,'#000000',0,.1)
def pol(cx,cy,pts): return pts
def oval(L,W,c,vein=None): # a leaf from its stalk at 0,0 upwards
    s=f'<path d="M0 0 C{f(-W)} {f(-L*.22)} {f(-W)} {f(-L*.72)} 0 {f(-L)} C{f(W)} {f(-L*.72)} {f(W)} {f(-L*.22)} 0 0 Z" fill="{c}"/>'
    return s+(ln(f'M0 {f(-L*.08)} V{f(-L*.82)}',vein,max(1.6,L*.05)) if vein else '')
def lobed(r,lobes,c,vein,deep=.55,wide=.34): # a palm-shaped leaf, its stalk at 0,0; lobes = (angle from up, length)
    tips=[(r*l*math.sin(math.radians(a)),-r*l*math.cos(math.radians(a)),a,l) for a,l in lobes]
    d='M0 0 '
    for i,(x,y,a,l) in enumerate(tips):
        ar=math.radians(a); px,py=math.cos(ar),math.sin(ar); w=r*wide*l
        bx,by=r*l*deep*math.sin(ar),-r*l*deep*math.cos(ar)
        d+=f'L{f(bx*.72-px*w*.62)} {f(by*.72-py*w*.62)} C{f(bx*1.15-px*w)} {f(by*1.15-py*w)} {f(x-px*w*.62)} {f(y-py*w*.62)} {f(x)} {f(y)} C{f(x+px*w*.62)} {f(y+py*w*.62)} {f(bx*1.15+px*w)} {f(by*1.15+py*w)} {f(bx*.72+px*w*.62)} {f(by*.72+py*w*.62)} '
    s=pa(d+'Z',c)+el(0,-r*.3,r*.36,r*.32,c)
    return s+ln(''.join(f'M0 {f(-r*.1)} L{f(x*.78)} {f(y*.78)} ' for x,y,a,l in tips),vein,r*.045)
FIG=((-104,.62),(-52,.9),(0,1.06),(52,.9),(104,.62)); VINE=((-112,.66),(-56,.9),(0,1),(56,.9),(112,.66)); GOURD=((-120,.7),(-62,.86),(0,.92),(62,.86),(120,.7))
def scatter(blobs,step,jit):
    P=[]; 
    y=min(b[1]-b[3] for b in blobs); y1=max(b[1]+b[3] for b in blobs); row=0
    while y<y1:
        x=min(b[0]-b[2] for b in blobs)+(row%2)*step/2; x1=max(b[0]+b[2] for b in blobs)
        while x<x1:
            px,py=x+rnd.uniform(-jit,jit),y+rnd.uniform(-jit,jit)
            if any(((px-b[0])/b[2])**2+((py-b[1])/b[3])**2<1 for b in blobs): P.append((px,py))
            x+=step
        y+=step*.86; row+=1
    return P
def canopy(blobs,base,under,cols,leaf,step,jit,cx=256,cy=200,spread=1.0,edge=1.05,turn=26,mix=.45):
    s=''.join(el(b[0],b[1]+8,b[2],b[3],under) for b in blobs)+''.join(el(b[0],b[1],b[2]*.95,b[3]*.93,base) for b in blobs)
    big=[(b[0],b[1],b[2]*edge,b[3]*edge) for b in blobs]
    xs=[b[0] for b in blobs]; ys=[b[1]-b[3] for b in blobs]; top=min(ys); bot=max(b[1]+b[3] for b in blobs); L,Rr=min(b[0]-b[2] for b in blobs),max(b[0]+b[2] for b in blobs)
    for x,y in sorted(scatter(big,step,jit),key=lambda p:-p[1]):
        t=.62*(1-(y-top)/(bot-top))+.38*((x-L)/(Rr-L)); k=min(len(cols)-1,max(0,int(t*len(cols)+rnd.uniform(-mix,mix))))
        a=math.degrees(math.atan2(x-cx,cy-y))*spread+rnd.uniform(-turn,turn)
        s+=g(leaf(cols[k]),x,y,1,a)
    return s
def shine(x,y,r): return el(x-r*.32,y-r*.36,r*.26,r*.18,'#FFFFFF',-35,.6)
# ---- fruits, drawn once for the tree and once big for the basket
def date(L,c='#A44E22',d='#7F3817',l='#CC7A44'): return el(0,L*.5,L*.29,L*.5,c)+pa(f'M{f(-L*.29)} {f(L*.5)} A{f(L*.29)} {f(L*.5)} 0 0 0 0 {f(L)} A{f(L*.2)} {f(L*.5)} 0 0 1 {f(-L*.12)} {f(L*.06)} A{f(L*.29)} {f(L*.5)} 0 0 0 {f(-L*.29)} {f(L*.5)} Z',d,.8)+el(L*.1,L*.32,L*.06,L*.16,l)+pa(f'M{f(-L*.14)} {f(L*.06)} Q0 {f(-L*.08)} {f(L*.14)} {f(L*.06)} Q0 {f(L*.14)} {f(-L*.14)} {f(L*.06)} Z','#F0B95A')
def olivef(L,c,d): return el(0,L*.5,L*.36,L*.5,c)+pa(f'M{f(-L*.36)} {f(L*.5)} A{f(L*.36)} {f(L*.5)} 0 0 0 {f(L*.1)} {f(L*.98)} A{f(L*.4)} {f(L*.55)} 0 0 1 {f(-L*.16)} {f(L*.06)} A{f(L*.36)} {f(L*.5)} 0 0 0 {f(-L*.36)} {f(L*.5)} Z',d,.85)+el(L*.12,L*.3,L*.07,L*.13,'#FFFFFF',20,.55)
def figf(L,c='#7B4A97',d='#5D3478',l='#A279BC'):
    O=f'M{f(-L*.07)} {f(L*.02)} Q0 {f(-L*.03)} {f(L*.07)} {f(L*.02)} C{f(L*.12)} {f(L*.22)} {f(L*.5)} {f(L*.34)} {f(L*.5)} {f(L*.64)} C{f(L*.5)} {f(L*.92)} {f(L*.24)} {f(L)} 0 {f(L)} C{f(-L*.24)} {f(L)} {f(-L*.5)} {f(L*.92)} {f(-L*.5)} {f(L*.64)} C{f(-L*.5)} {f(L*.34)} {f(-L*.12)} {f(L*.22)} {f(-L*.07)} {f(L*.02)} Z'
    s=pa(O,c)+clip(O,pa(f'M{f(-L*.6)} 0 H{f(-L*.02)} C{f(-L*.1)} {f(L*.34)} {f(-L*.42)} {f(L*.6)} {f(-L*.08)} {f(L*1.05)} H{f(-L*.6)} Z',d))
    if L>100: s+=ln(f'M{f(L*.02)} {f(L*.16)} C{f(L*.03)} {f(L*.5)} {f(L*.04)} {f(L*.74)} {f(L*.02)} {f(L*.92)} M{f(L*.07)} {f(L*.18)} C{f(L*.2)} {f(L*.42)} {f(L*.26)} {f(L*.7)} {f(L*.16)} {f(L*.9)}',d,L*.014,.55)
    return s+el(L*.27,L*.52,L*.06,L*.11,l,-24)+rr(-L*.045,-L*.1,L*.09,L*.15,L*.03,'#7FA35A')
def pome(r,c='#D43B45',d='#AE2734',l='#E86A6E'): return pa(f'M{f(-r*.3)} {f(-r*.84)} L{f(-r*.44)} {f(-r*1.42)} L{f(-r*.17)} {f(-r*1.18)} L0 {f(-r*1.5)} L{f(r*.17)} {f(-r*1.18)} L{f(r*.44)} {f(-r*1.42)} L{f(r*.3)} {f(-r*.84)} Z',d)+el(0,0,r*1.04,r,c)+pa(f'M{f(-r*1.04)} 0 A{f(r*1.04)} {f(r)} 0 0 0 {f(r*.2)} {f(r*.98)} Q{f(-r*.72)} {f(r*.6)} {f(-r*.5)} {f(-r*.86)} A{f(r*1.04)} {f(r)} 0 0 0 {f(-r*1.04)} 0 Z',d,.75)+el(r*.42,-r*.42,r*.3,r*.2,l,38)+el(r*.5,-r*.5,r*.12,r*.08,'#FFFFFF',38,.75)
def bunch(r,rows,c='#7A4BA8',d='#5E3689',l='#A57FCB'):
    s=''; y=0
    for k,n in enumerate(rows):
        for i in range(n):
            x=(i-(n-1)/2)*r*1.72; s+=ci(x,y,r,(d if i<n/3 else c))+ci(x+r*.3,y-r*.32,r*.3,l)
        y+=r*1.5
    return s
def gourdf(h,c='#B9CC6E',d='#97AE4E',l='#DCE8A6'): return pa(f'M{f(-h*.09)} {f(-h*.86)} Q0 {f(-h*.98)} {f(h*.09)} {f(-h*.86)} Q{f(h*.12)} {f(-h*.62)} {f(h*.26)} {f(-h*.46)} Q{f(h*.44)} {f(-h*.06)} 0 0 Q{f(-h*.44)} {f(-h*.06)} {f(-h*.26)} {f(-h*.46)} Q{f(-h*.12)} {f(-h*.62)} {f(-h*.09)} {f(-h*.86)} Z',c)+pa(f'M{f(-h*.09)} {f(-h*.86)} Q{f(-h*.12)} {f(-h*.62)} {f(-h*.26)} {f(-h*.46)} Q{f(-h*.44)} {f(-h*.06)} 0 0 Q{f(-h*.26)} {f(-h*.12)} {f(-h*.12)} {f(-h*.44)} Q{f(-h*.02)} {f(-h*.62)} {f(-h*.03)} {f(-h*.92)} Z',d)+el(h*.13,-h*.27,h*.055,h*.13,l,-12)+el(h*.035,-h*.72,h*.025,h*.08,l)+pa(f'M{f(-h*.05)} {f(-h*.88)} L{f(-h*.03)} {f(-h*1.04)} L{f(h*.05)} {f(-h*1.06)} L{f(h*.05)} {f(-h*.88)} Z','#7A9A48')
def cuke(L,c='#4F9A4C',d='#37803B',l='#8CC96F'): W=L*.17; return rr(-W,-L/2,2*W,L,W,c)+clip(f'M{f(-W)} {f(-L/2+W)} A{f(W)} {f(W)} 0 0 1 {f(W)} {f(-L/2+W)} V{f(L/2-W)} A{f(W)} {f(W)} 0 0 1 {f(-W)} {f(L/2-W)} Z',rr(-W,-L/2,W*.72,L,0,d)+rr(W*.3,-L*.38,W*.26,L*.72,W*.13,l))+''.join(ci(x*W,y*L,L*.014,'#DDF0C8') for x,y in ((-.1,-.3),(.05,-.12),(-.15,.05),(.08,.2),(-.1,.34)))+pa(f'M{f(-W*.4)} {f(-L*.49)} Q0 {f(-L*.62)} {f(W*.5)} {f(-L*.6)} L{f(W*.4)} {f(-L*.49)} Z','#6DB05C')
def ear(h,c='#E9B94F',d='#CF9A35',l='#F6D888',awn=True): # an ear of wheat, foot at 0,0
    s=''.join(ln(f'M{f(x*h*.12)} {f(-h*(.3+.1*k))} L{f(x*h*(.24+.02*k))} {f(-h*(.66+.12*k))}','#E3BC62',h*.012) for k in range(5) for x in (-1,1)) if awn else ''
    return s+ln(f'M0 0 V{f(-h*.7)}',d,h*.035)+''.join(leafp(h*.27,h*.1,(d if x<0 else c),x*24,0,-h*(.04+.145*k)) for k in range(5) for x in (-1,1))+leafp(h*.28,h*.09,l,0,0,-h*.7)
def gingerroot(w,c='#DDB077',d='#BE8C52',l='#EFCF9F'):
    B=((0,0,.27,.17,0),(-.27,-.05,.19,.14,-14),(.27,-.04,.2,.14,16),(-.13,-.18,.1,.13,-12),(.13,-.17,.1,.14,10),(-.42,-.12,.1,.09,-30),(.43,-.14,.1,.1,30))
    s=''.join(el(x*w,y*w+w*.02,a*w,b*w,d,r) for x,y,a,b,r in B)+''.join(el(x*w+w*.01,y*w-w*.012,a*w*.94,b*w*.88,c,r) for x,y,a,b,r in B)
    return s+el(.15*w,-.2*w,.05*w,.05*w,l)+el(.33*w,-.09*w,.08*w,.04*w,l,14)+el(-.1*w,-.22*w,.045*w,.05*w,l)+''.join(f'<path d="M{f(x*w)} {f(y*w)} q{f(q*w)} {f(.06*w)} 0 {f(.13*w)}" fill="none" stroke="{d}" stroke-width="{f(w*.014)}" stroke-linecap="round"/>' for x,y,q in ((-.14,-.03,-.03),(0,-.06,.03),(.15,-.03,.03),(-.3,-.07,-.03),(.3,-.02,.03)))
# ---- date palm
def frond(x,y,a,L,droop,c,d):
    ar=math.radians(a); ex,ey=x+L*math.cos(ar),y-L*math.sin(ar)+droop; mx,my=x+L*.55*math.cos(ar),y-L*.62*math.sin(ar)-droop*.28
    s=''; n=13
    for i in range(2,n+1):
        t=i/n; px=(1-t)**2*x+2*t*(1-t)*mx+t*t*ex; py=(1-t)**2*y+2*t*(1-t)*my+t*t*ey
        dx=2*(1-t)*(mx-x)+2*t*(ex-mx); dy=2*(1-t)*(my-y)+2*t*(ey-my); an=math.degrees(math.atan2(dx,-dy)); l=L*(.36*math.sin(math.pi*min(1,t*.86+.1))+.09)
        s+=leafp(l,L*.05,d,an-42,px,py)+leafp(l,L*.05,c,an+42,px,py)
    return s+leafp(L*.16,L*.04,c,an,ex,ey)+ln(f'M{f(x)} {f(y)} Q{f(mx)} {f(my)} {f(ex)} {f(ey)}',d,L*.028)
def datepalm():
    T='M224 470 Q234 330 238 200 H282 Q284 330 296 470 Q260 480 224 470 Z'
    s=sh(130)+pa(T,'#A67A50')+clip(T,pa('M200 480 L214 180 H252 Q246 340 244 480 Z','#875F3B')+''.join(ln(f'M{222+(i%2)*6} {204+i*27} L{260} {222+i*27} L{298-(i%2)*6} {204+i*27}','#6E4A2C',7) for i in range(11))+''.join(ln(f'M{262} {216+i*27} L{292} {200+i*27}','#C79A6C',4) for i in range(11)))
    B=[(200,190,76,'#2F7F45','#23683A'),(-20,190,76,'#2F7F45','#23683A'),(168,196,60,'#3B9150','#2F7F45'),(12,196,60,'#3B9150','#2F7F45')]
    Fr=[(148,186,34,'#4BA55C','#38894A'),(32,186,34,'#4BA55C','#38894A'),(122,146,14,'#5DB96B','#469D56'),(58,146,14,'#5DB96B','#469D56'),(90,122,0,'#73C97E','#54AC63')]
    s+=''.join(frond(260,186,a,l,dr,c,d) for a,l,dr,c,d in B)
    for x0,k in ((-1,-1),(1,1)): 
        s+=ln(f'M{260+x0*8} 184 Q{260+x0*52} 172 {260+x0*62} 208','#E9A640',9)
        for i,(dx,dy) in enumerate(((-24,8),(0,2),(24,8),(-14,30),(12,28),(-24,48),(26,46),(0,52),(-10,72),(14,72),(2,90))): s+=g(date(30),260+x0*62+dx,200+dy)
    return s+''.join(frond(260,188,a,l,dr,c,d) for a,l,dr,c,d in Fr)+el(260,192,26,15,'#38894A')
A['plant_date_palm']=datepalm()
# ---- olive: a twisted pale trunk, a wide airy crown of narrow silver-green leaves
def olive():
    s=sh(170)+pa('M206 474 Q226 430 214 392 Q206 352 236 322 L200 262 L222 252 L252 304 Q262 316 268 300 L304 246 L324 258 L292 324 Q306 352 296 392 Q286 432 314 474 Q260 484 206 474 Z','#A79E90')
    s+=pa('M206 474 Q226 430 214 392 Q206 352 236 322 L200 262 L222 252 L252 304 Q236 344 246 384 Q256 432 240 478 Z','#877D6E')+ln('M270 336 Q258 372 272 404 Q280 436 270 466 M288 356 Q280 380 286 402','#877D6E',7)+el(262,360,8,13,'#6E6557')
    B=((138,214,92,62),(372,214,92,62),(256,226,108,56),(188,142,88,62),(326,142,88,62),(256,108,84,56))
    s+=canopy(B,'#8FA784','#6F8A68',('#6F8A68','#86A07C','#A3BB97','#C9DABD'),lambda c:oval(40,8.5,c),19,6,256,240,.6,.98,46,.9)
    for x,y,c,d in ((120,222,'#6F7E35','#556226'),(172,170,'#4A4038','#332B25'),(214,232,'#6F7E35','#556226'),(262,150,'#4A4038','#332B25'),(300,214,'#4A4038','#332B25'),(346,156,'#6F7E35','#556226'),(392,216,'#4A4038','#332B25'),(228,96,'#6F7E35','#556226'),(156,246,'#4A4038','#332B25'),(344,246,'#6F7E35','#556226')): s+=g(olivef(32,c,d),x,y)
    return s
A['plant_olive']=olive()
# ---- fig: smooth grey trunk, big lobed leaves, purple and green figs
def fig():
    s=sh(160)+pa('M226 474 Q238 420 234 352 L164 270 L184 254 L246 312 L248 220 H270 L272 312 L332 254 L352 270 L286 352 Q282 420 298 474 Q260 484 226 474 Z','#B9B0A5')+pa('M226 474 Q238 420 234 352 L164 270 L184 254 L246 312 L254 352 Q256 420 248 480 Z','#9A9085')+ln('M262 372 q14 4 24 0 M256 412 q16 5 28 0','#9A9085',5)
    s+=''.join(el(x,y,a,b,'#3C8145') for x,y,a,b in ((160,226,82,62),(352,226,82,62),(256,170,120,86)))
    L=[(116,262,-74,74,0),(398,262,74,74,0),(168,276,-128,62,0),(346,276,128,62,0),(256,262,180,60,0),(136,206,-58,84,1),(378,206,58,84,1),(210,236,-34,74,1),(304,236,34,74,1),(180,160,-42,90,2),(332,160,42,90,2),(256,190,4,88,2),(256,122,0,88,3)]
    for x,y,a,r,k in L: s+=g(lobed(r,FIG,('#478F4E','#57A35A','#68B566','#7CC576')[k],('#357A3F','#418C48','#4F9E53','#5DAE5E')[k],.5,.33),x,y,1,a)
    for x,y,c,d,l in ((190,256,'#7B4A97','#5D3478','#A279BC'),(322,252,'#7B4A97','#5D3478','#A279BC'),(256,214,'#7B4A97','#5D3478','#A279BC'),(140,234,'#A9BE62','#879C45','#D0DE98'),(372,232,'#A9BE62','#879C45','#D0DE98')): s+=g(figf(50,c,d,l),x,y)
    return s
A['plant_fig']=fig()
# ---- pomegranate: a bushy small tree of several stems, glossy leaves, flame flowers, big red fruit
def pomeg():
    s=sh(150)+''.join(ln(q,c,w) for q,c,w in (('M244 470 Q230 380 176 286','#8A6243',20),('M268 470 Q284 380 338 286','#8A6243',20),('M256 472 Q250 380 256 270','#A57A55',26),('M250 440 Q222 380 214 300','#A57A55',15),('M264 440 Q290 380 300 300','#8A6243',15)))
    B=((150,252,78,60),(362,252,78,60),(256,262,100,56),(188,172,84,66),(324,172,84,66),(256,122,80,60))
    s+=canopy(B,'#3F8E48','#2F7439',('#3A8543','#4B9C50','#60B25F','#7DC774'),lambda c:oval(42,12,c,None),27,5,256,250,.8)
    for x,y in ((210,110),(326,136),(148,196),(392,214),(262,196)): s+=''.join(leafp(24,9,c,a,x,y) for a,c in ((-64,'#E8622F'),(64,'#E8622F'),(-26,'#F58246'),(26,'#F58246')))+pa(f'M{x-8} {y-2} H{x+8} L{x+5} {y+15} H{x-5} Z','#C94726')+ci(x,y-7,4,'#FFD66B')
    for x,y,r in ((194,234,34),(318,226,36),(256,292,32),(130,276,27),(384,280,27)): s+=g(pome(r),x,y)
    return s
A['plant_pomegranate']=pomeg()
# ---- lote (sidr): a rugged brown trunk, a rounded, drooping crown of small oval leaves, little golden fruit
def lote():
    s=sh(160)+pa('M218 474 Q240 430 232 390 Q214 350 236 318 L170 258 L186 240 L250 292 L254 200 H274 L280 290 L336 240 L352 256 L290 326 Q306 352 288 392 Q284 432 304 474 Q260 484 218 474 Z','#8F6845')+pa('M218 474 Q240 430 232 390 Q214 350 236 318 L170 258 L186 240 L250 292 Q250 350 258 390 Q258 434 244 480 Z','#704E31')+ln('M272 344 q-10 24 2 48 M284 410 q-6 22 4 44','#704E31',6)
    B=((132,232,82,58),(380,232,82,58),(112,282,44,38),(400,282,44,38),(256,222,96,58),(184,154,88,64),(328,154,88,64),(256,110,84,58))
    s+=canopy(B,'#6A9B4C','#50803A',('#5C8F42','#71A551','#88B962','#A5CF7C'),lambda c:oval(27,11,c),22,4,256,250,.8)
    for x,y in ((120,214),(176,250),(108,286),(204,170),(256,232),(306,150),(262,96),(340,234),(396,206),(404,284),(158,140),(352,110),(290,196),(226,120)): s+=ci(x,y,13,'#E9A23B')+pa(f'M{x-13} {y} A13 13 0 0 0 {x+3} {y+12.6} A17 17 0 0 1 {x-7} {y-11} A13 13 0 0 0 {x-13} {y} Z','#CB8128')+ci(x+4,y-5,3.4,'#FBD58D')
    return s
A['plant_lote']=lote()
# ---- arak (the miswak shrub): many thin stems from the ground, drooping pale branches, small pink berries
def arak():
    s=sh(170)+''.join(ln(q,c,w) for q,c,w in (('M250 472 Q210 380 112 300','#A98663',13),('M264 472 Q304 380 402 300','#8E6D4C',13),('M252 472 Q226 360 176 250','#A98663',15),('M262 472 Q290 360 338 250','#8E6D4C',15),('M256 474 Q252 360 236 230','#BD9B78',16),('M260 474 Q268 360 282 230','#A98663',14)))
    B=((114,262,74,56),(398,262,74,56),(92,316,40,40),(420,316,40,40),(196,226,84,58),(318,226,84,58),(172,160,76,56),(342,160,76,56),(256,130,94,62))
    s+=canopy(B,'#96B78C','#76996F',('#85A87B','#9ABB8F','#B1CDA5','#CBE0BF'),lambda c:oval(38,12.5,c),26,5,256,250,.85)
    for x,y in ((108,266),(172,186),(220,250),(256,132),(306,246),(342,182),(406,268),(90,322),(424,322)):
        s+=ln(f'M{x} {y-16} V{y+22}','#7C9A6A',3.5)+''.join(ci(x+dx,y+dy,8,c)+ci(x+dx+2.5,y+dy-3,2.2,'#FFFFFF',.7) for dx,dy,c in ((-8,-6,'#D9577F'),(8,-2,'#C2406A'),(-7,9,'#C2406A'),(8,13,'#D9577F'),(0,25,'#D9577F')))
    return s
A['plant_arak']=arak()
# ---- grapes on a pergola
def grapes():
    s=sh(180)+rr(98,150,22,322,8,'#C08A58')+rr(98,150,9,322,4,'#A06C42')+rr(392,150,22,322,8,'#C08A58')+rr(392,150,9,322,4,'#A06C42')
    s+=ln('M232 474 Q220 400 244 330 Q262 270 236 212 Q214 176 176 160','#6F4C30',17)+ln('M244 330 Q276 260 330 170','#6F4C30',12)+rr(74,140,364,20,9,'#D0A06A')+rr(86,204,340,13,6,'#C08A58')
    for x,k in ((166,1),(346,1),(256,1.08)): s+=g(ln('M0 -34 V-8','#7A5A36',6)+bunch(13.5,(5,6,5,4,3,2,1)),x,244 if k==1 else 256,k)
    for x,y,a,r,c in ((112,190,-150,54,0),(400,190,150,54,0),(206,206,168,48,0),(306,206,192,48,0),(92,140,-70,66,0),(420,140,70,66,0),(140,150,-26,78,1),(256,158,0,72,1),(372,150,26,78,1),(196,142,-14,82,2),(316,142,14,82,2)): s+=g(lobed(r,VINE,('#4B934F','#5CA85C','#72BB6C')[c],('#397D40','#47944B','#58A658')[c],.62,.44),x,y,1,a)
    return s+ln('M442 176 q22 4 18 24 q-6 14 -16 4 q-2 -10 8 -10 M70 176 q-22 4 -18 24 q6 14 16 4 q2 -10 -8 -10','#8CC96F',5)
A['plant_grapes']=grapes()
# ---- gourd vine
def gourd():
    s=sh(200)+ln('M44 446 Q120 392 200 420 Q300 456 380 412 Q430 384 470 336','#4B934F',14)
    for x,y,a,r,c in ((108,434,-28,92,0),(420,412,34,92,0),(206,416,-12,120,1),(330,398,18,118,1),(268,352,4,116,2)): s+=g(lobed(r,GOURD,('#4B934F','#5CA85C','#72BB6C')[c],('#397D40','#47944B','#58A658')[c],.72,.56),x,y,1,a)
    s+=ln('M470 336 q22 -14 14 -36 q-12 -14 -20 2 q0 14 14 10 M62 440 q-26 -6 -28 -26 q6 -14 16 -4','#8CC96F',6)
    for x,y in ((108,366),(262,262),(408,340)): s+=''.join(g(el(0,-17,11,15,'#FFFFFF'),x,y,1,a) for a in range(0,360,72))+ci(x,y,8.5,'#F6C445')
    return s+g(gourdf(178),200,470,1,-6)+g(gourdf(136),336,472,1,9)
A['plant_gourd']=gourd()
# ---- sprouts: foot at y 470, bigger than before
def spr(s): return sh(96,478)+el(256,470,62,15,'#8A5E3C')+el(256,465,48,9,'#A9764C')+s
G1,G2,G3='#5CA85C','#7AC173','#9AD58C'
def lf(L,W,c,x,y,a,v='#4B934F'): return g(oval(L,W,c,v),x,y,1,a)
A['sprout_herb']=spr(ln('M256 466 Q252 400 256 336','#7AB862',15)+lf(118,40,G1,256,348,-62)+lf(118,40,G2,256,348,62)+lf(66,20,G3,256,342,-14)+lf(66,20,G3,256,342,18))
A['sprout_tree']=spr(ln('M256 466 Q248 380 258 270','#9A6B43',16)+lf(104,34,G1,254,372,-66)+lf(104,34,G2,256,350,64)+lf(112,36,G2,258,288,-44)+lf(112,36,G1,258,288,48)+lf(112,34,G3,258,284,2))
A['sprout_palm']=spr(''.join(g(leafp(L,W,c,0)+ln(f'M0 -6 V{-L*.8}','#469D56',4),256,462,1,a) for a,L,W,c in ((-52,190,24,'#469D56'),(52,190,24,'#469D56'),(-27,236,26,'#5DB96B'),(27,236,26,'#5DB96B'),(0,262,27,'#7CCB83')))+el(256,462,18,12,'#C9A66E'))
A['sprout_vine']=spr(ln('M252 466 Q228 400 262 346 Q292 298 262 252','#6DB05C',14)+ln('M262 252 q-12 -36 20 -44 q26 0 20 24 q-10 14 -20 2','#8CC96F',8)+g(lobed(104,VINE,G1,'#47944B',.66,.46),244,392,1,-72)+g(lobed(104,VINE,G2,'#58A658',.66,.46),272,336,1,70)+g(lobed(74,VINE,G3,'#6DB05C',.66,.46),266,274,1,-52))
A['sprout_grass']=spr(''.join(leafp(L,W,c,a,x,466) for a,L,W,c,x in ((-34,170,17,'#5CA85C',240),(34,170,17,'#5CA85C',272),(-18,220,19,'#7AC173',248),(20,214,19,'#7AC173',264),(0,250,20,'#9AD58C',256))))
# ---- picked: shown small in a white circle, so big and simple
A['harvest_dates']=ln('M256 64 Q250 110 176 150 M256 64 Q258 120 256 168 M256 64 Q264 110 338 150','#C98B3C',15)+g(date(210),170,140,1,14)+g(date(210),342,140,1,-14)+g(date(226),256,170)+leafp(100,24,'#5DB96B',62,256,74)
A['harvest_olives']=ln('M112 142 Q250 86 400 138','#8A6A45',14)+g(oval(150,30,'#93AC88','#7D9874'),196,116,1,-68)+g(oval(150,30,'#A9C09D','#8FA784'),318,112,1,68)+g(olivef(196,'#7C8C3C','#5F6D2A'),158,160,1,10)+g(olivef(196,'#4F453C','#362E28'),354,160,1,-10)+g(olivef(210,'#6F7E35','#556226'),256,216)
A['harvest_figs']=g(lobed(180,FIG,'#5CA85C','#47944B',.5,.33),290,190,1,26)+g(figf(270),168,190,1,8)+el(362,346,118,122,'#5D3478')+el(362,346,108,112,'#F3E3C8')+el(362,350,80,84,'#E2687F')+''.join(el(362+58*math.cos(i*.524),350+61*math.sin(i*.524),5,9,'#FBD9A8',math.degrees(i*.524)+90)+(el(362+32*math.cos(i*.524),350+34*math.sin(i*.524),4,8,'#FBD9A8',math.degrees(i*.524)+90) if i%2 else '') for i in range(12))+el(362,350,16,18,'#F6B9A8')
A['harvest_pomegranates']=g(pome(150),232,292)+g(oval(150,44,'#5CA85C','#47944B'),330,140,1,64)+el(372,372,70,74,'#F6D9B0')+el(372,372,84,88,'#D43B45')+el(376,374,66,70,'#FBE6C4')+''.join(ci(376+x,374+y,15,('#D9364A','#EF6A78')[i%2])+ci(380+x,369+y,4,'#FFFFFF',.8) for i,(x,y) in enumerate(((0,-42),(-30,-26),(30,-26),(-14,-12),(16,-10),(-40,6),(40,6),(-2,16),(-26,30),(26,32),(0,46))))
A['harvest_grapes']=ln('M256 66 Q262 90 256 130','#7A5A36',18)+g(bunch(36,(4,5,4,3,2,1)),256,176)+g(lobed(140,VINE,'#5CA85C','#47944B',.62,.44),244,148,1,-74)+g(lobed(110,VINE,'#72BB6C','#58A658',.62,.44),270,140,1,74)+el(256,140,20,20,'#5CA85C')
A['harvest_gourd']=g(oval(150,54,'#5CA85C','#47944B'),262,84,1,72)+g(gourdf(390),244,470,1,-6)
A['harvest_cucumbers']=g(cuke(400),190,262,1,-20)+g(cuke(400,'#5CA85C','#418C48','#9AD58C'),328,262,1,18)+''.join(g(el(0,-20,13,18,'#F6C445'),262,420,1,a) for a in range(0,360,72))+ci(262,420,11,'#E9A23B')
A['harvest_ginger']=g(gingerroot(410),256,300)
A['harvest_wheat']=''.join(ln(f'M{256+dx*1.6} 200 L256 380 L{256-dx*.8} 470','#CFA448',12) for dx in (-66,-34,0,34,66))+''.join(g(ear(230,awn=False),256+dx,230-abs(dx)*-.2,1,a) for dx,a in ((-112,-28),(112,28),(-58,-13),(58,13),(0,0)))+rr(206,358,100,34,14,'#D9584E')+rr(206,358,34,34,14,'#B4433A')
# ---- tools
def basket():
    s=sh(172,470)+ln('M112 236 Q256 -14 400 236','#8A5E3C',28)+ln('M116 226 Q256 -4 396 226','#B98253',13)
    B='M82 232 H430 L392 438 Q388 460 366 460 H146 Q124 460 120 438 Z'; w=''
    for r in range(5):
        for c in range(9):
            w+=rr(72+c*44-(r%2)*22,246+r*43,40,37,9,('#D0A06A','#C08A58')[(r+c)%2])
    s+=pa(B,'#8A5E3C')+clip(B,w+pa('M60 230 H140 L170 470 H60 Z','#6F4C30',.28))
    return s+rr(66,212,380,38,17,'#B98253')+''.join(rr(74+i*33.5,214,22,34,9,'#DDB082') for i in range(11))
A['garden_basket']=basket()
def can():
    s=sh(160)+pa('M322 356 L418 196 L446 212 L350 412 Z','#4A8FCC')+pa('M322 356 L418 196 L430 203 L336 384 Z','#6FB0E3')+f'<g transform="rotate(-32 446 176)">'+pa('M414 206 L402 160 H492 L480 206 Z','#4A8FCC')+el(447,160,46,15,'#8FCBF0')+''.join(ci(447+x,160+y,3.6,'#2F6FA8') for x,y in ((-28,0),(-14,-5),(-14,5),(0,0),(14,-5),(14,5),(28,0)))+'</g>'
    s+=ln('M118 300 Q40 300 54 372 Q64 424 122 420','#4A8FCC',24)+ln('M148 236 Q230 92 312 236','#4A8FCC',26)+ln('M156 226 Q232 104 300 214','#6FB0E3',9)
    B='M108 246 H352 L366 428 Q368 464 332 464 H128 Q92 464 94 428 Z'
    s+=pa(B,'#5EA9E3')+clip(B,rr(80,240,86,240,0,'#4A8FCC')+rr(300,240,26,190,13,'#A5D8F7')+rr(80,318,300,24,0,'#FFF1D6')+rr(80,318,86,24,0,'#E9D6B4'))+el(230,246,122,24,'#4A8FCC')+el(230,248,100,15,'#2F6FA8')
    return s+''.join(g(el(0,-21,14,19,'#FFFFFF'),240,394,1,a) for a in range(0,360,72))+ci(240,394,12,'#FFD66B')
A['garden_can']=can()
A['garden_packet']=sh(136)+pa('M126 116 H386 L400 462 Q400 474 388 474 H124 Q112 474 112 462 Z','#F6E3B6')+pa('M126 116 H172 L164 474 H124 Q112 474 112 462 Z','#E3CB93')+pa('M122 128 L126 84 '+' '.join(f'L{126+13*(2*i+1)} {98} L{126+26*(i+1)} {84}' for i in range(10))+' L390 128 V176 H120 Z','#7ABF6B')+pa('M122 128 L126 84 L139 98 L152 84 L165 98 L172 92 L168 176 H120 Z','#5CA24C')+rr(118,170,276,12,4,'#5CA24C')+ci(256,300,96,'#5CA24C')+ci(256,300,86,'#EAF6DC')+''.join(g(oval(56,16,c),x,440,1,a) for x,a,c in ((216,-72,'#5CA24C'),(296,72,'#7ABF6B'),(236,-52,'#7ABF6B'),(276,52,'#5CA24C')))+ci(256,432,11,'#F08A9B')
A['garden_plot']=PLOT if 'PLOT' in globals() else ''
def plot():
    s=el(256,310,208,104,'#6E4A30')+el(256,300,208,102,'#94643F')+el(256,294,186,86,'#A9764C')
    for y,a in ((246,120),(278,164),(312,172),(346,138)): s+=ln(f'M{256-a} {y} Q{256-a/2} {y-15} 256 {y} T{256+a} {y}','#8A5B39',9)+ln(f'M{256-a+10} {y+10} Q{256-a/2} {y-4} 256 {y+10}','#BC8A5E',4)
    for x,y,r in ((150,262,8),(344,250,7),(210,330,8),(320,326,9),(396,300,7),(116,302,7)): s+=el(x,y,r*1.3,r,'#C9A077')
    for x,y,k in ((58,318,1),(454,318,1),(110,372,.9),(402,372,.9)): s+=''.join(leafp(46*k*l,9*k,c,a,x,y) for a,l,c in ((-34,.8,'#5CA24C'),(34,.8,'#5CA24C'),(0,1,'#7ABF6B')))
    return s
A['garden_plot']=plot()
A['garden_sun']=''.join(g(pa('M-26 -150 Q0 -262 26 -150 Z','#F7B23B'),256,256,1,a) for a in range(0,360,45))+''.join(g(pa('M-20 -150 Q0 -226 20 -150 Z','#FBC95A'),256,256,1,a+22.5) for a in range(0,360,45))+ci(256,256,140,'#F9C445')+ci(262,250,126,'#FDD867')+el(306,190,40,26,'#FFEBA3',40)
# ---- the two pale seeds, easier to see
def seeds(L,W,c,d,l): return ''.join(g(oval(L,W,d)+g(oval(L*.86,W*.8,c),2,-L*.06)+el(W*.22,-L*.62,W*.14,L*.12,l),x,y,1,a) for x,y,a in ((172,296,-20),(256,262,8),(344,296,24),(206,372,-34),(300,376,30)))
A['seed_cucumber']=seeds(84,30,'#F1DDA4','#C9A85F','#FFFFFF'); A['seed_gourd']=seeds(98,46,'#E9CC8C','#B98F4E','#FFF6DC')
A['seed_ginger']=g(gingerroot(250),256,280)
for n,k in (('date_palm',.9),('olive',.85),('fig',.87),('pomegranate',.88),('lote',.85),('arak',.85)): A['plant_'+n]=f'<g transform="translate({f(256*(1-k))} {f(474*(1-k))}) scale({k})">'+A['plant_'+n]+'</g>'
for n,b in A.items(): write(n,b,512,512)
print(len(A))
