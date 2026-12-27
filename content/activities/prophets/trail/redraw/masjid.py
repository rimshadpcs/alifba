from base import *
M={}; DW,W1,LW='#7A4E30','#A8703F','#C78F5A'; ST=('#EFE3CC','#D8C5A2','#FBF4E4'); GRN=('#4FA872','#3A8A5B','#8CCF9F'); BL=('#5E8FD9','#4574BC','#9BBDF0'); TEAL=('#2F8E88','#23736E','#62B8AE')
def moonfin(x,y,k=1): return g(rr(-4,-54,8,54,3,'#C48F2E')+ci(0,-16,12,'#E9B949')+ci(3,-19,5,'#F7D67C')+crescent(0,-74,22),x,y,k)
def bigdome(x,y,r,c): # ribbed, standing on y
    h=r*1.12; d=f'M{f(x-r)} {y} C{f(x-r*1.2)} {f(y-h*.55)} {f(x-r*.6)} {f(y-h*.92)} {x} {f(y-h*1.12)} C{f(x+r*.6)} {f(y-h*.92)} {f(x+r*1.2)} {f(y-h*.55)} {f(x+r)} {y} Z'
    s=pa(f'M{x-r*1.3} {y} V{y-h*1.3} H{x} C{x-r*.6} {y-h*.84} {x-r*.72} {y-h*.4} {x-r*.52} {y} Z',c[1])+pa(f'M{x+r*.3} {y-h*.9} C{x+r*.76} {y-h*.66} {x+r*.9} {y-h*.38} {x+r*.8} {y-h*.12} C{x+r*.66} {y-h*.4} {x+r*.5} {y-h*.66} {x+r*.3} {y-h*.9} Z',c[2],.95)
    s+=''.join(ln(f'M{x} {f(y-h*1.12)} Q{f(x+q*r*1.15)} {f(y-h*.7)} {f(x+q*r*.82)} {y}',c[1],r*.03,.7) for q in (-.45,.1,.5)); return shape(d,c[0],s)
def star_band(x,y,w,h,c,n): return rr(x,y,w,h,3,c[0])+rr(x,y,w*.2,h,3,c[1])+''.join(star8(x+w*(i+.5)/n,y+h/2,h*.36,'#FFF3D6')+ci(x+w*(i+.5)/n,y+h/2,h*.13,c[0]) for i in range(n))
def arches(x,y,w,h,n,gap,c='#7A4E30',gl='#FFD98A'):
    q=(w-gap*(n+1))/n; return ''.join(pa(arch(x+gap+i*(q+gap)-6,y-h-6,q+12,h+6),ST[1])+pa(arch(x+gap+i*(q+gap),y-h,q,h),c)+pa(arch(x+gap+i*(q+gap)+q*.24,y-h*.8,q*.52,h*.8),gl) for i in range(n))
def d_dome():
    s=sh(190,256,446)+bigdome(112,330,50,BL)+moonfin(112,276,.4)+bigdome(400,330,50,BL)+moonfin(400,276,.4)
    s+=rr(62,328,388,112,6,ST[0])+rr(62,328,72,112,6,ST[1])+rr(52,320,408,18,7,ST[2])+rr(52,320,90,18,7,ST[0])
    s+=rr(138,266,236,58,6,ST[0])+rr(138,266,48,58,6,ST[1])+star_band(138,276,236,34,TEAL,7)+bigdome(256,268,122,GRN)+moonfin(256,134,.95)+rr(126,258,260,16,7,'#E9B949')+rr(126,258,56,16,7,'#C48F2E')
    return s+arches(74,440,364,78,5,20)+rr(46,434,420,16,6,ST[1])
M['dome']=tile(g(d_dome(),0,6),*SKY,GRASS)
def d_lantern():
    s=''.join(f'<circle cx="256" cy="286" r="{r}" fill="#FFE39A" fill-opacity="{o}"/>' for r,o in ((196,.28),(150,.4),(108,.5)))
    return s+ln('M256 -10 V72','#B98530',9)+g(qlantern(390),256,64)
M['lantern']=tile(d_lantern(),'#F9DDB4','#FDEFD2',CARPET)
def d_mihrab():
    s=rr(0,0,512,416,0,ST[0])+rr(0,0,62,416,0,ST[1])+star_band(-6,44,524,40,TEAL,13)
    s+=pa(arch(118,112,276,304,150),'#C48F2E')+pa(arch(126,112,268,304,146),'#F2C75C')+pa(arch(142,130,228,286,122),'#23736E')+clip(arch(142,130,228,286,122),pa('M142 130 H200 V416 H142 Z','#1B5D59',.7)+''.join(star8(142+38*i+(19 if j%2 else 0),146+j*26,10,'#57AFA6',.75) for i in range(7) for j in range(5))+pa(arch(176,190,160,226,86),'#F7E7C4')+pa(arch(176,190,160,226,86)+' M210 416 V262 Q214 214 262 192 L176 190 V416 Z','#E3CB9C',.6)+pa(arch(196,212,128,204,70),'#FFF6E0'))
    for x in (136,352): s+=rr(x,238,24,170,6,ST[2])+rr(x,238,8,170,5,ST[1])+rr(x-6,226,36,18,5,'#E9B949')+rr(x-6,402,36,16,5,'#E9B949')
    s+=g(lamp(120),256,146)+rr(-10,408,532,20,0,ST[1])
    return s+g(mat(150,96),256,428)
M['mihrab']=tile(d_mihrab(),'#F3E2C2','#FBF0DA',CARPET,sparks=False)
def d_minaret():
    s=sh(120,256,446)
    def sec(w0,w1,y0,y1,c=ST): return pa(f'M{256-w0/2} {y0} L{256-w1/2} {y1} H{256+w1/2} L{256+w0/2} {y0} Z',c[0])+pa(f'M{256-w0/2} {y0} L{256-w1/2} {y1} H{256-w1*.2} L{256-w0*.2} {y0} Z',c[1])
    def bal(y,w): return pa(f'M{256-w*.36} {y+30} L{256-w/2} {y} H{256+w/2} L{256+w*.36} {y+30} Z',ST[1])+rr(256-w/2-6,y-32,w+12,34,5,'#FFFDF6')+rr(256-w/2-6,y-32,w*.24,34,5,ST[0])+''.join(pa(arch(256-w/2+4+i*(w-8)/6+3,y-25,(w-8)/6-7,21),TEAL[0]) for i in range(6))+rr(256-w/2-10,y-38,w+20,9,4,'#E9B949')
    s+=sec(120,136,310,440)+sec(100,112,190,300)+sec(72,82,116,168)
    s+=star_band(200,322,112,26,TEAL,4)+pa(arch(230,366,52,74),DW)+pa(arch(240,378,32,62),'#FFD98A')+bal(292,150)+pa(arch(238,214,36,54),DW)+pa(arch(245,222,22,46),'#FFD98A')+bal(170,122)+pa(arch(242,124,28,20),DW)
    s+=rr(210,104,92,16,6,'#E9B949')+pa('M214 106 C214 78 238 62 256 26 C274 62 298 78 298 106 Z',GRN[0])+pa('M214 106 C214 78 238 62 256 26 C244 66 236 80 238 106 Z',GRN[1])+pa('M264 52 C272 74 288 82 288 100 C280 86 268 76 264 52 Z',GRN[2])
    return s+moonfin(256,34,.56)
M['minaret']=tile(g(d_minaret(),0,28*.9,.97)if 0 else g(d_minaret(),10,34,.96),*SKY,GRASS,sparks=True)
def d_minbar():
    s=sh(190,256,446)
    # the steps rise from the left to a seat under a canopy
    P='M56 440 V400 H100 V362 H144 V324 H188 V286 H232 V248 H300 V440 Z'
    s+=shape(P,W1,pa('M56 440 V430 H300 V440 Z',DW)+''.join(rr(56+44*i,400-38*i,46,10,0,LW) for i in range(5)))
    s+=''.join(star8(x,y,17,'#E9B949')+ci(x,y,6,W1) for x,y in ((262,300),(262,352),(218,352),(262,404),(218,404),(174,404)))
    s+=ln('M66 338 L246 184',DW,17)+ln('M66 334 L246 180',LW,8)+''.join(ln(f'M{x} {y0} V{y1}',DW,8) for x,y0,y1 in ((78,332,400),(122,294,362),(166,256,324),(210,218,286)))
    s+=ln('M66 326 V438',DW,18)+ln('M69 326 V438',LW,8)+ci(66,316,15,'#E9B949')+ci(69,313,6,'#F7D67C')
    s+=rr(292,240,136,200,6,W1)+rr(292,240,30,200,6,DW)+pa(arch(332,300,72,140),DW)+pa(arch(342,314,52,126),'#F6E3BD')+rr(284,232,152,18,6,LW)
    s+=rr(300,120,16,116,4,DW)+rr(406,120,16,116,4,LW)+rr(316,130,90,104,0,'#3F7F68')+rr(316,130,24,104,0,'#2F6652')+pa('M316 120 H406 V152 Q361 120 316 152 Z',W1)
    s+=rr(284,106,154,20,6,'#E9B949')+rr(284,106,40,20,6,'#C48F2E')
    return s+bigdome(361,108,54,GRN)+moonfin(361,50,.5)
M['minbar']=tile(g(d_minbar(),16,34,.95),'#F3E2C2','#FCF2DE',CARPET)
M['prayer_mat']=tile(g(mat(268,396,'#C4483F','#DE6E60','#F2C75C'),256,56),'#DCEBE0','#EEF6EE',FLOOR)
def d_quran():
    s=el(256,232,200,150,'#FFE7A6',0,.55)+sh(150,256,446)
    for q in (-1,1): s+=pa(f'M{256+q*150} 440 L{256+q*108} 440 L{256-q*70} 296 L{256-q*30} 270 Z',(DW,W1)[q>0])+pa(f'M{256+q*150} 440 L{256+q*136} 440 L{256-q*44} 278 L{256-q*30} 270 Z',(W1,LW)[q>0],.8)
    s+=star8(256,322,20,'#E9B949')+ci(256,322,7,W1)
    for q in (-1,1): # the two boards, the cover, the pages
        s+=pa(f'M256 330 L{256+q*196} 236 L{256+q*206} 256 L256 356 Z',(DW,W1)[q>0])+pa(f'M256 316 L{256+q*198} 214 L{256+q*204} 232 L256 340 Z','#23806A')
        s+=pa(f'M256 318 Q{256+q*90} 226 {256+q*196} 212 V84 Q{256+q*96} 92 256 176 Z','#E3CB9C')+pa(f'M256 308 Q{256+q*88} 214 {256+q*188} 200 V76 Q{256+q*90} 84 256 164 Z',('#F5E9CD','#FFFBF0')[q>0])
        s+=f'<path d="M{256+q*26} 278 Q{256+q*92} 206 {256+q*168} 188 V100 Q{256+q*92} 112 {256+q*26} 170 Z" fill="none" stroke="#E9B949" stroke-width="6" stroke-linejoin="round"/>'
        s+=star8(256+q*100,170,17,'#F2C75C')+ci(256+q*100,170,6,'#3FA38E')
    return s+pa('M250 160 H262 V312 L256 320 L250 312 Z','#DCC48F')+pa('M256 316 L268 372 L256 362 L246 376 Z','#D2574B')
M['quran_stand']=tile(d_quran(),'#D5E9E2','#EAF5F0',CARPET)
def shoes(x,y,c,d,k=1): # a pair, toes to the front
    return g(''.join(pa(f'M{q-24} 0 Q{q-30} -34 {q-14} -46 Q{q} -54 {q+14} -46 Q{q+30} -34 {q+24} 0 Q{q} 10 {q-24} 0 Z',c)+pa(f'M{q-24} 0 Q{q-30} -34 {q-14} -46 Q{q-12} -20 {q-6} 5 Q{q-18} 4 {q-24} 0 Z',d)+pa(f'M{q-13} -30 Q{q} -40 {q+13} -30 L{q+10} -46 Q{q} -52 {q-10} -46 Z','#4A3A34')+rr(q-24,-4,48,9,4,'#F7EBD5') for q in (-29,29)),x,y,k)
def d_rack():
    s=sh(180,256,448)+rr(66,82,380,356,12,DW)+rr(84,100,344,320,4,'#8E5C38')+rr(84,100,60,320,4,'#7A4E30')
    for j,(y,P) in enumerate(((198,(('#5E8FD9','#4574BC'),('#E07A5F','#BE5D45'))),(306,(('#F2C75C','#D9A33F'),('#4FA872','#3A8A5B'))),(414,(('#B07FD0','#8E5DB0'),('#EDEFF4','#C6CCD8'))))):
        for i,(c,d) in enumerate(P): s+=shoes(172+i*168,y,c,d,1.12)
        s+=rr(74,y,364,16,4,LW)+rr(74,y+11,364,7,3,W1)
    return s+rr(66,82,18,356,6,W1)+rr(428,82,18,356,6,LW)+rr(54,70,404,24,9,LW)+rr(54,84,404,10,5,W1)
M['shoe_rack']=tile(d_rack(),'#F3E2C2','#FCF2DE',FLOOR)
def d_tasbih():
    s=f'<path d="M256 62 C420 62 450 210 396 292 C360 342 292 344 262 356 C214 344 150 340 116 292 C62 210 92 62 256 62 Z" fill="none" stroke="#D9A33F" stroke-width="5"/>'
    P=[]
    def C(p,t): u=1-t; return tuple(u**3*p[0][i]+3*u*u*t*p[1][i]+3*u*t*t*p[2][i]+t**3*p[3][i] for i in (0,1))
    segs=[((256,62),(420,62),(450,210),(396,292)),((396,292),(360,342),(292,344),(256,356)),((256,356),(214,344),(150,340),(116,292)),((116,292),(62,210),(92,62),(256,62))]
    pts=[C(sg,i/60) for sg in segs for i in range(60)]; L=[0]
    for a,b in zip(pts,pts[1:]+pts[:1]): L.append(L[-1]+math.hypot(b[0]-a[0],b[1]-a[1]))
    n=33; j=0
    for i in range(n):
        t=L[-1]*((i+.5)/n)
        while L[j+1]<t: j+=1
        x,y=pts[j]; q=i in (5,27); r=17.5 if not q else 19
        s+=ci(x,y,r,'#C48F2E' if q else TEAL[1])+ci(x+2,y-2,r*.82,'#F2C75C' if q else TEAL[0])+ci(x+6,y-7,r*.3,'#FFFFFF',.75)
    s+=rr(246,352,20,26,8,'#C48F2E')+ci(256,366,20,'#D9A33F')+ci(259,362,14,'#F7D67C')+pa('M244 384 H268 L284 456 Q256 470 228 456 Z',TEAL[0])+pa('M244 384 H254 L248 462 Q236 461 228 456 Z',TEAL[1])+''.join(ln(f'M{256+q*3} 396 L{256+q*7} 456',TEAL[2],3,.7) for q in (-1,1,2.4))
    return s+rr(242,380,28,12,5,'#E9B949')
M['tasbih']=tile(g(d_tasbih(),0,-4),'#F6E3BD','#FDF1D8',CARPET)
def d_wudu():
    s=rr(52,62,408,250,14,'#EAF3FA')+clip('M66 62 H446 Q460 62 460 76 V312 H52 V76 Q52 62 66 62 Z',''.join(rr(52+j*51+3,62+i*51+3,45,45,6,('#D3E6F5','#BFD9EE')[(i+j)%2])+(star8(52+j*51+25.5,62+i*51+25.5,13,'#8DB8E0') if (i+j)%2 else '') for i in range(5) for j in range(8)))
    s+=rr(44,54,424,20,8,ST[0])+rr(44,54,100,20,8,ST[1])
    for x in (136,256,376):
        s+=ci(x,140,25,'#C48F2E')+ci(x+2,138,19,'#F2C75C')+rr(x-8,92,16,34,6,'#C48F2E')+rr(x-28,82,56,17,8,'#E9B949')+ln(f'M{x} 142 V176 Q{x} 194 {x} 200','#D9A33F',26)+ln(f'M{x+5} 146 V194','#F7D67C',7)+rr(x-18,196,36,14,5,'#C48F2E')
        s+=pa(f'M{x-10} 210 H{x+10} L{x+13} 352 H{x-13} Z','#6BB9EA')+pa(f'M{x-3} 210 H{x+6} L{x+7} 352 H{x-3} Z','#D3EEFC')
    s+=pa('M36 318 H476 L456 430 Q454 444 438 444 H74 Q58 444 56 430 Z',ST[0])+pa('M36 318 H130 L128 444 H74 Q58 444 56 430 Z',ST[1])+rr(26,304,460,32,14,ST[2])+rr(26,304,110,32,14,ST[0])+el(256,322,206,13,'#57AEE6')+''.join(el(x,322,34,7,'#D3EEFC') for x in (136,256,376))
    s+=star_band(150,366,212,38,TEAL,5)
    return s+''.join(ci(x,y,5,'#6BB9EA') for x,y in ((108,300),(166,296),(228,300),(286,294),(348,300),(404,296)))
M['wudu']=tile(g(d_wudu(),0,8),*SKY,('#CBB48C','#B89F75'),sparks=False)
C={f'masjid/card_{n}':s for n,s in M.items()}
