from kit import *
from things import *
from gates import lin,rad,glow,spark
import math,random
def W(n,s,w,h): write(n,s,w,h)
def soft(d,c,w=14): return pa(d,c)+ln(d,c,w)      # a shape with rounded corners
D=lambda s:'<defs>'+s+'</defs>'
# ---------- the land ----------
def hill(y,parts,c,W=2400,H=1200): return pa(f'M0 {H} L'+' L'.join(f'{x} {f(y+sum(a*math.sin(x/n+p) for a,n,p in parts))}' for x in range(0,W+1,16))+f' L{W} {H} Z',c)
def landscape():
    s=hill(620,((40,260,0),),'#B9DDA4')+hill(644,((26,210,1.4),),'#A3D08C')
    for x,y,h,c in ((60,640,96,'green'),(150,652,70,'teal'),(262,668,60,'green'),(1880,650,74,'green'),(1960,656,104,'teal'),(2320,640,110,'green'),(2230,650,76,'green'),(812,640,50,'green'),(1420,634,46,'green')):
        s+=g(tree(h,'green') if c=='green' else pine(h),x,y)
    s+=hill(676,((10,330,.6),),'#8CC670')+pa('M0 860 Q500 790 1150 850 T2400 800 V1200 H0 Z','#7FBC63')+pa('M0 1060 Q700 1000 1300 1050 T2400 1030 V1200 H0 Z','#72B057')
    for x,y,w in ((760,742,150),(1560,900,190),(820,980,170),(1290,770,120),(300,1010,200)): s+=el(x,y,w,13,'#9AD07D',0,.7)
    # the garden bed, its three holes under the plants
    s+=el(2090,1010,300,22,'#5E9A47',0,.55)+rr(1806,886,568,122,46,'#8A5A3A')+rr(1806,878,568,116,46,'#B98253')+rr(1826,892,528,86,34,'#8E5E3E')+rr(1826,892,528,30,20,'#7B4F33')
    for i in range(16): s+=el(1850+i*32.5,966-(i%3)*5,9,5,'#A87650')
    for x in (1920,2088,2256): s+=el(x,948,46,20,'#A06D48')+el(x,946,34,13,'#5E3A25')
    for i in range(12): s+=el(1830+i*47,996,24,13,('#C9D0D8','#B4BDC8','#DBE0E6')[i%3])+el(1834+i*47,991,13,5,'#EEF1F4',0,.8)
    for x,y,u in ((90,1000,34),(330,1110,44),(560,1010,30),(740,1130,46),(1000,1150,40),(1660,1120,46),(1500,1000,30),(1760,1070,34),(2060,1130,46),(2330,1110,40),(860,770,24),(1380,860,28),(1640,770,24),(700,900,26)): s+=g(tuft(u),x,y)
    for x,y,c in ((180,1080,'#FFFFFF'),(470,1130,'#FFE08A'),(1840,1130,'#FFFFFF'),(2210,1090,'#F7B7C6'),(640,1080,'#F7B7C6'),(1590,1070,'#FFE08A')): s+=''.join(ci(x+11*math.cos(q*1.2566),y+11*math.sin(q*1.2566),8,c) for q in range(5))+ci(x,y,7,'#F2A93B' if c!='#FFE08A' else '#FFFFFF')
    s+=g(rock(76),40,1150)+g(rock(60),2366,1070)
    W('landscape',s,2400,1200)
def dome():
    def ring(m,t,c,o): # a band t wide, m in from the edge, its foot on the horizon
        q=lambda k: f'M{k} 700 A{1200-k} {f(686-k*.72)} 0 0 1 {2400-k} 700'
        return f'<path d="{q(m)} H{2400-m-t} A{1200-m-t} {f(686-(m+t)*.72)} 0 0 0 {m+t} 700 Z" fill="{c}" fill-opacity="{o}"/>'
    s=ring(14,16,'#FFFFFF',.75)+ring(30,62,'#4FAAE8',.62)+ring(92,58,'#74C0F2',.46)+ring(150,54,'#A3D7F8',.32)+ring(204,48,'#CDEBFC',.2)+ring(252,42,'#E6F6FE',.1)
    W('sky-dome',s,2400,700)
FD='M70 64 Q170 26 330 40 T640 34 Q800 26 846 84 Q900 150 876 236 Q858 330 740 332 Q560 350 420 336 T140 332 Q30 318 22 214 Q14 110 70 64 Z'
def fields():
    s=pa(FD,'#B98A54')+g(pa(FD,'#DDB67E'),0,-9)
    R=random.Random(4); c=''
    c+=pa('M0 0 H900 V120 Q600 160 380 110 T0 140 Z','#E8C793',.75)
    for d in ('M120 40 L170 110 L130 180 L190 250 L170 340','M170 110 L280 130 L330 80 L320 30','M280 130 L320 210 L190 250','M320 210 L440 220 L480 330','M330 80 L470 100 L440 220','M470 100 L540 30','M470 100 L600 150 L570 250 L440 220','M600 150 L710 110 L690 30','M710 110 L880 150','M710 110 L740 220 L570 250 L600 340','M740 220 L890 250','M740 220 L760 335','M130 180 L10 170'): c+=ln(d,'#A8763F',7)+ln(d,'#C4935A',2.5)
    s+=clip(FD,g(c,0,-9))
    for x,y in ((226,196),(520,186),(812,206),(90,282),(640,296)): s+=''.join(ln(f'M0 0 Q{b} -18 {b*2} {-34+abs(b)}','#B98A45',5).replace('<path',f'<path transform="translate({x} {y})"') for b in (-9,-2,6,11))
    W('field-dry',s,900,360)
    s=pa(FD,'#4E9444')+g(pa(FD,'#7CC562'),0,-9)
    c=pa('M0 0 H900 V120 Q600 160 380 110 T0 140 Z','#96D67A',.9)+pa('M0 250 Q240 220 460 262 T900 240 V360 H0 Z','#68B452')
    s+=clip(FD,g(c,0,-9))
    for x,y,u in ((66,120,28),(190,96,24),(400,84,26),(560,92,24),(800,120,28),(120,226,34),(300,186,30),(470,216,34),(660,176,30),(790,246,36),(220,306,38),(400,300,34),(580,312,40),(720,310,32)): s+=g(tuft(u,'#A2DE80','#4F9C46'),x,y)
    for x,y,h,c in ((150,196,92,'#F0708A'),(262,270,100,'#FFFFFF'),(352,170,86,'#FFC53D'),(520,300,104,'#F58F4E'),(610,190,88,'#B08BE0'),(726,256,98,'#F0708A'),(836,214,84,'#FFFFFF')): s+=g(flower(h,c),x,y)
    W('field-green',s,900,360)
# ---------- mountains ----------
MT='M8 492 L74 330 Q96 290 124 312 L150 330 L262 56 Q300 -2 344 54 L436 226 L466 252 Q494 276 508 312 L592 492 Z'
SN='M262 56 Q300 -2 344 54 L400 160 L366 198 L334 166 L300 216 L266 172 L228 206 L204 196 Z'
def mount(stripe):
    ct=''
    if not stripe:
        ct+=rr(0,0,600,500,0,'#A9B4E2')+pa('M306 0 L322 146 L296 230 L330 330 L292 500 H0 V0 Z','#8B97D0')
        ct+=pa('M306 200 L350 300 L330 400 L380 500 H470 L410 360 L372 250 Z','#BCC6EE')+pa('M128 290 L150 380 L120 500 H0 V300 Z','#7985C2')+pa('M470 300 L500 400 L488 500 H600 V400 Z','#C6CFF2')
    else:
        cols=['#E58A66','#FFF4E6','#D2513F','#F0A986','#FFF4E6','#D2513F','#E58A66','#FFF4E6','#C24535']
        y=96
        for i,c in enumerate(cols):
            h=(60,30,52,44,26,56,46,30,120)[i]; ct+=pa(f'M-10 {y} Q150 {y+46} 306 {y+6} T610 {y+30} V{y+h+60} H-10 Z',c); y+=h
        ct+=pa('M306 0 L322 146 L296 230 L330 330 L292 500 H0 V0 Z','#5A1F3A',.17)+pa('M128 290 L150 380 L120 500 H0 V300 Z','#5A1F3A',.14)
    ct+=pa(SN,'#FFFFFF')+clip(SN,pa('M304 0 L322 154 L300 216 L190 230 V0 Z','#D9E2F6'))
    ct+=pa('M74 330 Q96 290 124 312 L142 324 L122 348 L104 332 L82 356 L62 360 Z','#F2F5FD')
    return D(f'<clipPath id="mt"><path d="{MT}"/><path d="{MT}"/></clipPath>')+f'<g clip-path="url(#mt)">{ct}</g>'
# ---------- tent ----------
def tent2():
    s=el(200,284,142,12,'#4F8A3C',0,.35)+pa('M200 50 Q170 170 72 282 H200 Z','#E9A24E')+pa('M200 50 Q230 170 328 282 H200 Z','#F8C370')
    s+=pa('M200 50 Q186 170 128 282 H158 Q194 160 200 50 Z','#F6EAD2')+pa('M200 50 Q214 170 272 282 H242 Q206 160 200 50 Z','#FFF6E3')
    s+=pa('M200 112 Q196 210 164 283 H236 Q204 210 200 112 Z','#7A4A2C')+pa('M200 112 Q196 210 164 283 H186 Q202 210 200 112 Z','#F4DDB4')+pa('M200 112 Q204 210 236 283 H214 Q198 210 200 112 Z','#FFEBC8')
    s+=rr(196,30,8,30,4,'#8A5E3C')+pa('M204 30 L240 40 L204 52 Z','#3FB39A')
    W('tent',s,400,300)
    s=''
    for k in (-1,1):
        s+=ln(f'M{200+k*8} 74 Q{200+k*110} 170 {200+k*172} 262','#FFF6E3',6)+ln(f'M{200+k*52} 150 Q{200+k*100} 200 {200+k*138} 268','#FFF6E3',5)
        for x,h in ((172,46),(138,38)): s+=g(el(0,-6,15,5,'#4F8A3C',0,.45)+rr(-6,-h,12,h-4,5,'#8A5E3C')+rr(0,-h,6,h-4,3,'#B07A4A')+rr(-10,-h-3,20,10,5,'#C99565'),200+k*x,296,1,-k*-14 if k<0 else 14)
    W('tent-pegs',s,400,300)
# ---------- plants ----------
def plants():
    s=el(150,290,60,9,'#4B2E1C',0,.35)+ln('M150 290 Q144 230 152 160','#5FA55A',13)+ln('M154 288 Q149 230 156 164','#7CC26C',5)
    for a,L,c,d in ((-62,104,'#6FBE5E','#4F9C46'),(58,110,'#8AD274','#62B053')): s+=leafp(L,46,d,a,151,196)+g(pa(f'M0 0 Q34 {-L*.5} 0 {-L} Q8 {-L*.5} 0 0 Z',c),151,196,1,a)
    for a,c in ((-22,'#7CC96A'),(20,'#9ADD84')): s+=leafp(66,24,c,a,152,166)
    W('sprout',s,300,300)
    s=el(200,490,74,9,'#4B2E1C',0,.3)+g(palm(318,1.62),196,492)
    for k,(dx,dy) in enumerate(((-44,0),(36,8),(-4,18))):
        s+=ln(f'M204 172 Q{204+dx*.8} 176 {204+dx} {200+dy}','#C99565',6)+''.join(el(204+dx+q*17*(1-r*.2),206+dy+r*20,10,14,('#A8502C','#C46A35','#8E3F22')[int(q*2+r+k)%3]) for r in range(4) for q in ((-1,0,1) if r<2 else (-.5,.5) if r==2 else (0,)))
    W('date-palm',s,400,500)
    s=el(200,490,84,9,'#4B2E1C',0,.3)+pa('M176 492 Q186 420 178 330 H222 Q216 420 230 492 Z','#9A6B43')+pa('M204 492 Q206 420 204 330 H222 Q216 420 230 492 Z','#B88356')
    for x,y,r,c in ((112,250,78,'#4C9A4C'),(290,252,80,'#5FAE54'),(200,300,84,'#4C9A4C'),(150,170,88,'#5FAE54'),(250,162,88,'#6FBE5E'),(200,220,96,'#5FAE54'),(262,146,54,'#86D070'),(300,226,40,'#86D070'),(176,142,38,'#7CC96A')): s+=ci(x,y,r,c)
    for x,y,rot in ((120,238,20),(172,176,-20),(248,142,15),(302,212,-15),(222,256,12),(152,310,-12),(272,304,18),(92,290,0)): s+=leafp(30,11,'#A2DE80',rot+60,x+6,y-24)+leafp(26,10,'#3F8449',rot-60,x-2,y-24)+el(x,y,20,25,'#F2BE22',rot)+el(x+4,y-3,14,19,'#FFDD4A',rot)+el(x,y+24,5,5,'#F2BE22')+el(x+8,y-10,4,7,'#FFF3A8',rot)
    W('lemon-tree',s,400,500)
    s=el(200,490,160,8,'#4B2E1C',0,.25)
    for x in (62,320): s+=rr(x,128,20,366,6,'#9A6B43')+rr(x+10,128,10,366,5,'#B88356')
    s+=rr(32,120,336,20,8,'#B88356')+rr(32,134,336,8,4,'#8A5E3C')+rr(76,236,250,10,5,'#A87650')
    s+=ln('M200 484 Q172 420 206 350 T190 220 Q200 170 200 140','#7A5230',15)+ln('M204 484 Q178 420 211 350 T195 220','#9A6B43',5)+ln('M198 236 Q130 200 92 140 M196 230 Q270 200 304 140','#7A5230',9)
    def gr(x,y,k=1):
        o=ln(f'M{x} {y-22*k} V{y}','#5C8A3C',6)
        for r,n in enumerate((4,5,4,3,2,1)):
            for q in range(n): 
                X=x+(q-(n-1)/2)*21*k; Y=y+r*18*k; o+=ci(X,Y,12.5*k,('#7B3FA0','#8F52B8','#6B3390')[(q+r)%3])+ci(X+4*k,Y-4*k,3.6*k,'#C99BE6')
        return o
    s+=gr(120,176)+gr(278,180)+gr(200,268,.86)
    def vl(x,y,k,c,d,r=0): return g(pa('M0 26 L-10 14 L-34 18 L-28 0 L-40 -16 L-18 -18 L0 -40 L18 -18 L40 -16 L28 0 L34 18 L10 14 Z',c)+ln('M0 26 L-10 14 L-34 18 L-28 0 L-40 -16 L-18 -18 L0 -40 L18 -18 L40 -16 L28 0 L34 18 L10 14 Z',c,8)+ln('M0 24 V-24 M0 4 L-20 -8 M0 4 L20 -8',d,4),x,y,k,r)
    for x,y,k,c,r in ((54,120,1.0,'#4C9A4C',-20),(96,96,1.15,'#6FBE5E',8),(152,116,1.05,'#5FAE54',-10),(206,88,1.2,'#7CC96A',6),(262,112,1.05,'#5FAE54',14),(314,92,1.15,'#6FBE5E',-8),(348,122,1.0,'#4C9A4C',18),(66,196,.8,'#5FAE54',-24),(338,204,.8,'#6FBE5E',22),(174,232,.75,'#6FBE5E',-12),(232,226,.7,'#5FAE54',14)): s+=vl(x,y,k,c,'#3F8449',r)
    W('grapevine',s,400,500)
# ---------- flowers and birds, white first, then in colour ----------
def blooms(colour):
    P=lambda c,g_: c if colour else g_
    a,b,m='#FBFBFD','#DADFE8','#C6CDD9'; o=''
    def stem(x,h,bend=0): return ln(f'M{x} 292 Q{x+bend} {292-h*.5} {x} {292-h}','#4F9C46',9)+leafp(h*.42,h*.13,'#6FBE5E',52,x,276)+leafp(h*.36,h*.12,'#57A64C',-56,x,284)
    def petals(x,y,n,r,w,L,c,d,rot=0): return ''.join(f'<ellipse cx="0" cy="{f(-r)}" rx="{f(w)}" ry="{f(L)}" fill="{(d if q%2 else c)}" transform="translate({f(x)} {f(y)}) rotate({f(rot+q*360/n)})"/>' for q in range(n))
    # poppy-like red, tulip, daisy, sunflower, bluebells, five-petal pink
    o+=stem(60,150)+petals(60,136,6,28,21,25,P('#F0708A',a),P('#DB5474',b))+ci(60,136,19,P('#FFD166',m))+ci(63,132,10,P('#FFE9A8','#E7EBF1'))
    o+=stem(168,180,6)+pa('M128 64 Q122 132 168 134 Q214 132 208 64 L188 90 L168 54 L148 90 Z',P('#E8662F',b))+pa('M168 54 L188 90 L208 64 Q214 132 168 134 Q190 100 168 54 Z',P('#FF9457',a))
    o+=stem(284,140,-6)+petals(284,150,12,34,11,24,P('#FFFFFF' if not colour else '#8E6AD8',a),P('#A98BEA',b))+ci(284,150,20,P('#FFC53D',m))+ci(288,146,10,P('#FFE08A','#E7EBF1'))
    o+=stem(410,196,5)+petals(410,92,14,45,13,30,P('#FFC53D',a),P('#F2A528',b))+ci(410,92,33,P('#7A4A2C',m))+ci(415,87,22,P('#96613A','#D5DBE4'))
    o+=stem(526,150)+petals(526,144,5,30,25,28,P('#4FA8EC',a),P('#3A8FD8',b))+ci(526,144,17,P('#FFF3B0',m))+ci(529,141,8,P('#FFFFFF','#E7EBF1'))
    o+=stem(624,186,-5)+petals(624,104,8,31,16,25,P('#FF9FBE',a),P('#F27FA6',b))+petals(624,104,8,14,9,14,P('#FFC9DA','#FFFFFF'),P('#FFB6CD','#EBEEF4'),22)+ci(624,104,11,P('#FFD166',m))
    W('flowers-colour' if colour else 'flowers-grey',o,700,300)
def bird(p,k=1): # flying to the right; about 230 wide, its body's middle at 0,0
    c,d,belly,w1,w2,beak=p
    s=pa('M22 -20 Q10 -92 -44 -118 Q-52 -60 -22 -12 Z',d)                                # the far wing
    s+=pa('M-66 6 L-128 -16 Q-122 2 -132 12 Q-120 18 -126 34 Q-92 34 -58 24 Z',d)+pa('M-66 6 L-128 -16 Q-122 2 -132 12 L-62 16 Z',c)
    s+=pa('M-76 14 Q-50 -34 14 -36 Q30 -64 62 -60 Q96 -54 94 -20 Q90 34 22 44 Q-40 50 -76 14 Z',c)
    s+=pa('M-58 24 Q-20 24 20 14 Q62 4 88 -6 Q78 38 22 44 Q-26 50 -58 24 Z',belly)
    s+=pa('M88 -32 L122 -20 L89 -10 Z',beak)
    s+=pa('M30 -4 Q14 -70 -28 -108 Q-74 -92 -84 -44 Q-60 -48 -62 -28 Q-40 -34 -38 -12 Q-14 -18 -10 4 Q14 14 30 -4 Z',w1)+pa('M30 -4 Q14 -70 -28 -108 Q-46 -100 -58 -88 Q-22 -50 -10 4 Q14 14 30 -4 Z',w2)
    return s+ci(66,-32,8.5,'#1F2A44')+ci(69,-35,3,'#FFFFFF')
def birds(colour):
    A=('#F2705E','#D9543F','#FFE3CF','#F2A528','#FFCB52','#F2A528') if colour else ('#F1F3F7','#D3D9E3','#FFFFFF','#C9D0DC','#DDE2EA','#C3CAD6')
    B=('#2FA79B','#1F867E','#D8F5EA','#3A8FD8','#62B4F2','#F2A528') if colour else ('#E9EDF3','#CCD3DE','#FFFFFF','#C3CBD8','#D7DDE7','#C3CAD6')
    W('birds-colour' if colour else 'birds-grey',g(bird(A),164,206,1.06)+g(bird(B),430,136,1.06),600,300)
# ---------- sky pieces ----------
def cl(c,d,l): return pa('M70 214 Q18 210 20 164 Q24 122 72 122 Q78 62 142 58 Q178 14 236 36 Q282 52 288 98 Q348 86 372 130 Q392 190 336 212 Q332 214 324 214 Z',d)+pa('M96 188 Q36 186 34 150 Q42 122 78 126 Q82 70 146 66 Q180 22 234 42 Q278 58 282 108 Q344 92 366 132 Q376 176 322 184 Q310 188 300 188 Z',c)+pa('M150 88 Q180 44 230 58 Q196 62 180 92 Q164 84 150 88 Z M296 122 Q334 110 350 140 Q324 126 300 136 Z',l)
def clouds():
    W('cloud',cl('#FFFFFF','#CFE0EE','#F1F7FC').replace('#F1F7FC','#EEF5FB'),400,240)
    s=g(cl('#A9B6CB','#8794AE','#C3CDDD'),110,-14,1.5)+g(cl('#C3CDDD','#9FACC3','#DCE3ED'),20,140,1.24)+g(cl('#BAC5D8','#93A0B9','#D3DBE8'),400,150,1.2)+g(cl('#D3DBE8','#A9B6CB','#E9EEF5'),250,176,1.12)
    W('cloud-big',s,900,450)
def drop(x,y,k,c='#4FA3E3',l='#A9D8F8',rot=8): return g(pa('M0 -34 C8 -14 19 -2 19 12 A19 19 0 0 1 -19 12 C-19 -2 -8 -14 0 -34 Z',c)+el(6,10,4.5,8,l,-20),x,y,k,rot)
def fall():
    s=''.join(drop(50+c*100+(r%2)*50,54+r*84,(.85,1.05,.72)[(r+c)%3]) for r in range(5) for c in range(6 if r%2==0 else 5)); W('rain',s,600,500)
    R=random.Random(11); s=''
    for r in range(5):
        for c in range(5):
            x=60+c*118+(r%2)*40-(r==1)*0+R.uniform(-16,16); y=60+r*92+R.uniform(-16,16); q=R.choice((15,19,23)); x=min(max(x,30),570)
            s+=ci(x,y,q,'#9CC6E4')+ci(x+q*.12,y-q*.12,q*.84,'#F4FBFF')+ci(x+q*.3,y-q*.34,q*.26,'#FFFFFF')+pa(f'M{f(x-q*.5)} {f(y+q*.1)} Q{f(x-q*.3)} {f(y+q*.55)} {f(x+q*.2)} {f(y+q*.55)} Q{f(x-q*.2)} {f(y+q*.35)} {f(x-q*.5)} {f(y+q*.1)} Z','#CBE4F5')
    W('hail',s,600,500)
def sunp(r=74,R0=92,R1=140,n=12):
    s=''
    for i in range(n):
        L=R1 if i%2==0 else R0+(R1-R0)*.66; s+=g(pa(f'M-13 {-R0} Q0 {-R0-8} 13 {-R0} L4 {-L} Q0 {-L-6} -4 {-L} Z','#FFB627' if i%2 else '#FFC94A'),0,0,1,i*360/n)
    return s+ci(0,0,r,'#F9AE24')+ci(r*.05,-r*.05,r*.9,'#FFCB47')+ci(r*.18,-r*.2,r*.58,'#FFDD73')
def moonp(R=118):
    d=f'M{f(-R*.42)} {f(-R*.907)} A{R} {R} 0 1 0 {f(R*.707)} {f(R*.707)} A{f(R*1.27)} {f(R*1.27)} 0 0 1 {f(-R*.42)} {f(-R*.907)} Z'
    return pa(d,'#EFC765')+clip(d,g(pa(d,'#FFE9AE'),R*.07,-R*.05)+ci(-R*.66,R*.12,R*.1,'#F1D07C')+ci(-R*.3,R*.66,R*.085,'#F1D07C')+ci(-R*.68,-R*.28,R*.055,'#F1D07C')+ci(R*.14,R*.8,R*.05,'#F1D07C'))
def starfield(w,h,n,seed,lo,hi,big,fade=False,ok=lambda x,y:True):
    R=random.Random(seed); P=[]; s=''; t=0
    while len(P)<n and t<20000:
        t+=1; x,y=R.uniform(34,w-34),R.uniform(34,h-34)
        if ok(x,y) and all((x-a)**2+(y-b)**2>(w*h/n)*.34 for a,b in P): P.append((x,y))
    for i,(x,y) in enumerate(P):
        o=(1-.55*y/h) if fade else 1
        if i<big: s+=spark(x,y,R.uniform(hi*2.6,hi*3.8),('#FFFFFF','#FFE9AE')[i%2],round(o,2))
        else: s+=ci(x,y,R.uniform(lo,hi),('#FFFFFF','#CFE0FF','#FFE9AE')[i%3],round(o*R.uniform(.65,1),2))
    return s
def skies():
    W('sun',g(sunp(),150,150),300,300); W('moon',g(moonp(),150,150),300,300)
    W('stars',starfield(2400,700,110,7,3.5,7,24,True,lambda x,y: not(1900<x<2180 and 80<y<330) and (y<200 or (y<330 and not 760<x<1720) or (y<430 and (520<x<740 or 1780<x<1880)))),2400,700)
    s=D(lin('sp',((0,'#141B45',1),(.55,'#1E2658',1),(1,'#2A2F6B',1)),1,1)+rad('n1','#6E62C9',.5,.22)+rad('n2','#3E86C9',.4,.18)+rad('n3','#C46FB0',.32,.14))+rr(0,0,1600,900,0,'url(#sp)')
    s+=glow('n1',330,240,430)+glow('n2',1270,660,480)+glow('n3',1240,140,330)+glow('n2',180,800,300)
    s+=starfield(1600,900,170,21,1.6,4,20)
    W('space',s,1600,900)
# ---------- tools ----------
def tools():
    W('tools/sun',g(sunp(),150,150,.96),300,300)
    W('tools/cloud',g(cl('#D6E9F8','#8DBBE0','#F2F9FE'),6,8,.72)+drop(92,212,1.05)+drop(152,236,1.2)+drop(212,212,1.05),300,300)
    s=''
    for d,c,w in (('M26 118 H176 Q226 118 226 78 Q226 44 192 44 Q162 44 162 72','#5BA8E0',21),('M46 164 H232 Q276 164 276 202 Q276 236 242 236 Q216 236 216 212','#3F8FD0',21),('M20 210 H132 Q168 210 168 240 Q168 264 144 264','#82C0EC',19)): s+=ln(d,c,w)
    W('tools/wind',s,300,300)
    s=el(142,268,92,9,'#C9D3DD',0,.7)+ln('M84 122 Q70 40 138 42 Q196 44 190 120','#1F867E',17)
    s+=pa('M190 190 L250 104 L268 116 L206 236 Z','#2FA79B')+pa('M236 86 L292 122 Q296 134 284 136 L232 104 Q226 92 236 86 Z','#1F867E')
    s+=pa('M66 118 H212 L204 252 Q202 266 188 266 H88 Q74 266 72 252 Z','#3DBCAE')+pa('M66 118 H112 L112 266 H88 Q74 266 72 252 Z','#2A9A8F')+rr(56,106,166,24,12,'#5FD3C6')+pa('M158 172 C168 188 180 198 180 212 A22 22 0 0 1 136 212 C136 198 148 188 158 172 Z','#E4FBF6')
    s+=drop(276,166,.62)+drop(252,190,.6)+drop(284,212,.62)
    W('tools/can',s,300,300)
    s=ln('M34 236 Q84 288 150 252 T266 246','#F0708A',26)+ln('M44 220 Q90 262 150 232 T262 224','#FFC53D',15)
    s+=g(rr(-15,-206,30,150,15,'#B07A4A')+rr(1,-206,14,150,7,'#D29B66')+rr(-20,-66,40,44,6,'#C3CDDA')+rr(2,-66,18,44,5,'#E3E9F0')+rr(-20,-50,40,6,0,'#9AA8BA')+pa('M-22 -24 H22 Q30 14 0 58 Q-30 14 -22 -24 Z','#3A8FD8')+pa('M4 -24 H22 Q30 14 0 58 Q14 10 4 -24 Z','#62B4F2'),116,186,1,38)
    W('tools/brush',s,300,300)
# ---------- icons ----------
def disc(n,bg,s): W('icons/'+n,ci(150,150,146,'#FFFFFF')+clip('M150 14 A136 136 0 1 0 150.1 14 Z',rr(0,0,300,300,0,bg)+s),300,300)
def icons():
    hl=lambda y,c,d: pa(f'M0 {y} Q90 {y-34} 170 {y-6} T300 {y-14} V300 H0 Z',c)+pa(f'M0 {y+40} Q120 {y+10} 300 {y+44} V300 H0 Z',d)
    disc('sky','#D9F0FC',pa('M20 226 A130 176 0 0 1 280 226 Z','#5FB6EE')+pa('M52 226 A98 138 0 0 1 248 226 Z','#8FD0F6')+pa('M86 226 A64 98 0 0 1 214 226 Z','#C6E9FB')+hl(218,'#8CC670','#6BAF52'))
    disc('sun-moon','#1E2658',''.join(ci(x,y,q,'#FFFFFF') for x,y,q in ((190,58,4),(238,92,3),(222,60,2.5),(62,214,4),(96,244,3),(150,150,3),(118,222,2.5)))+spark(214,96,13)+spark(76,196,0.1)+spark(108,262,11,'#FFE9AE')+ln('M40 206 A150 150 0 0 1 150 66','#FFFFFF',4,.35).replace('/>',' stroke-dasharray="10 12"/>')+ln('M152 238 A150 150 0 0 0 262 128','#FFFFFF',4,.35).replace('/>',' stroke-dasharray="10 12"/>')+g(sunp(),98,120,.47)+g(moonp(),204,186,.42))
    disc('night-day','#8FD0F6',pa('M150 0 H300 V300 H150 Z','#28306E')+clip('M0 0 H150 V300 H0 Z',g(sunp(),150,142,.62))+clip('M150 0 H300 V300 H150 Z',ci(150,142,60,'#EFC765')+ci(154,138,54,'#FFE9AE')+rr(150,40,60,200,0,'#28306E',0)+ci(178,124,9,'#F1D07C')+ci(170,162,7,'#F1D07C')+spark(226,82,14)+spark(252,150,10,'#FFE9AE')+ci(232,186,4,'#FFFFFF')+ci(196,56,4,'#FFFFFF'))+pa('M0 236 Q80 200 150 226 V300 H0 Z','#8CC670')+pa('M150 226 Q220 250 300 216 V300 H150 Z','#3F6B62'))
    disc('rain','#CFE6F4',g(cl('#B4C1D5','#8794AE','#D3DBE8'),32,24,.6)+drop(92,190,.9)+drop(150,204,1)+drop(208,190,.9)+hl(254,'#8CC670','#6BAF52')+g(leafp(40,14,'#4F9C46',-34)+leafp(40,14,'#62B053',34),150,262))
    disc('clouds','#A9D9F5',g(cl('#A9B6CB','#8794AE','#C3CDDD'),92,48,.5)+g(cl('#FFFFFF','#CFE0EE','#F1F7FC'),22,86,.58)+''.join(ci(x,y,11,'#7FB4DA')+ci(x+1.5,y-1.5,9,'#FFFFFF') for x,y in ((88,240),(136,256),(184,236),(222,252))))
    disc('mountains','#CDEBFA',g(mount(False),20,76,.44)+g(mount(False),92,96,.40)+hl(262,'#8CC670','#6BAF52'))
    fr=lambda: g(ci(0,0,1,'#fff',0),0,0)
    s=el(82,116,27,39,'#8E3F22',14)+el(88,112,19,30,'#C46A35',14)+el(92,102,5,11,'#E59A62',14)+ln('M74 80 L68 64','#8A5E3C',7)
    s+=el(152,104,33,40,'#F2BE22')+el(157,100,25,33,'#FFDD4A')+el(152,142,8,7,'#F2BE22')+leafp(34,13,'#4F9C46',62,152,66)+el(165,88,5,10,'#FFF3A8')
    for r,n in enumerate((3,4,3,2,1)):
        for q in range(n): s+=ci(224+(q-(n-1)/2)*19,92+r*17,11.5,('#7B3FA0','#8F52B8','#6B3390')[(q+r)%3])+ci(227+(q-(n-1)/2)*19,88+r*17,3.4,'#C99BE6')
    s+=leafp(32,13,'#62B053',-50,224,84)+leafp(30,12,'#4F9C46',40,224,84)
    s+=pa('M0 206 Q38 188 76 206 T152 206 T228 206 T304 206 V300 H0 Z','#5BB4EA')+pa('M0 234 Q38 218 76 234 T152 234 T228 234 T304 234 V300 H0 Z','#3F95D6')
    disc('one-water','#E9F7DC',s)
    P=(('#F0708A','#DB5474'),('#FF9457','#E8662F'),('#FFC53D','#F2A528'),('#6FBE5E','#4F9C46'),('#4FA8EC','#3A8FD8'),('#A98BEA','#8E6AD8')); s=''
    for i,(c,d) in enumerate(P): s+=g(el(0,-62,32,46,d)+el(5,-64,24,38,c),150,150,1,i*60)
    disc('colours','#FFF6E3',s+ci(150,150,28,'#7A4A2C')+ci(154,146,19,'#96613A'))
if __name__=='__main__':
    landscape(); dome(); fields(); W('mountain',mount(False),600,500); W('mountain-stripes',mount(True),600,500); tent2(); plants(); blooms(True); blooms(False); birds(True); birds(False); clouds(); fall(); skies(); tools(); icons()
