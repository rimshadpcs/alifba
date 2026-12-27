from base import *
from masjid import moonfin,TEAL
C={}; R1='M52 0 H548 A52 52 0 0 1 600 52 V748 A52 52 0 0 1 548 800 H52 A52 52 0 0 1 0 748 V52 A52 52 0 0 1 52 0 Z'
def fr(c,w=10,i=22): return f'<rect x="{i}" y="{i}" width="{600-2*i}" height="{800-2*i}" rx="36" fill="none" stroke="{c}" stroke-width="{w}"/>'
def med(r,ring,fill,s,dk): return ci(300,406,r+22,'#000000',.1)+star8(300,400,r*1.42,dk)+star8(300,396,r*1.36,ring)+ci(300,396,r+6,dk)+ci(300,396,r,fill)+s
def lattice8(x0,y0,s,c,ce,o=1): return ''.join(star8(x0+i*s+(s/2 if j%2 else 0),y0+j*s*.5,s*.27,c,o)+ci(x0+i*s+(s/2 if j%2 else 0),y0+j*s*.5,s*.085,ce) for j in range(int(900/(s*.5))) for i in range(int(700/s)+1))
def diag(s,c,w,o): return ''.join(ln(f'M{-800+i*s} 0 l800 800 M{i*s} 0 l-800 800',c,w,o) for i in range(int(1500/s)))
b=rr(0,0,600,800,0,'#4B7FD3')+diag(100,'#6C9BE6',5,.8)+lattice8(0,0,100,'#A9C7F5','#F2C75C')+fr('#FFF3D6')+fr('#F2C75C',4,34)
C['masjid/card_back_masjid']=clip(R1,b+med(104,'#F2C75C','#FFF6E0',g(fstar(58,'#E9B949','#F7D67C'),300,398),'#2F5FAE'))
def archp(x,y,w,h,c,d): return pa(arch(x-w/2,y-h,w,h),d)+pa(arch(x-w/2+7,y-h+8,w-14,h-8),c)
b=rr(0,0,600,800,0,'#F3DDB0')+''.join(archp(i*86+(43 if j%2 else 0),92+j*92,70,78,'#FBEFD2','#E2BC6E')+star8(i*86+(43 if j%2 else 0),92+j*92-30,10,'#E2BC6E') for j in range(9) for i in range(8))+fr('#FFF9EA')+fr('#D9A33F',4,34)
C['hajj/card_back_hajj']=clip(R1,b+med(112,'#E9B949','#FFF9EA',el(300,478,86,10,'#000000',0,.12)+g(kaaba(142),300,466),'#B8802C'))
def sprig(x,y,rot,k=1): return g(ln('M0 26 V-20','#8CC47C',5)+''.join(leafp(26,9,c,a,0,yy) for a,yy,c in ((-46,14,'#A7D694'),(46,14,'#8CC47C'),(-40,-4,'#A7D694'),(40,-4,'#8CC47C'),(0,-18,'#A7D694'))),x,y,k,rot)
def paw(x,y,rot): return g(el(0,8,15,12,'#B4DDA0')+''.join(el(a,b,5.5,7,'#B4DDA0',r) for a,b,r in ((-15,-6,-24),(-5,-14,-8),(6,-14,8),(16,-6,24))),x,y,1,rot)
b=rr(0,0,600,800,0,'#D3ECC2')+''.join((sprig if (i+j)%2 else paw)(i*92+(46 if j%2 else 0)+4,40+j*76,((i*37+j*53)%50)-25) for j in range(11) for i in range(8))+fr('#FFFBEF')+fr('#7DBB68',4,34)
C['zoo/card_back_zoo']=clip(R1,b+med(116,'#7DBB68','#FFFBEF',clip('M190 396 a110 110 0 0 0 220 0 a110 110 0 0 0 -220 0 Z',rr(180,450,240,80,0,'#F0DCAE')+g(palm(116,.92),300,470)),'#4F9A57'))
def wave(y,o): return ''.join(pa(f'M{x} {y} q28 -34 56 0 q-28 -14 -56 0 Z','#8FC7EA',o) for x in range(-40+(35 if (y//44)%2 else 0),640,70))
b=rr(0,0,600,800,0,'#C3E3F6')+''.join(wave(y,1) for y in range(24,840,44))+fr('#FFFFFF')+fr('#5CA9DC',4,34)
C['water/card_back_water']=clip(R1,b+med(112,'#5CA9DC','#EFF9FE',pa('M300 312 C340 372 356 398 356 424 A56 56 0 0 1 244 424 C244 398 260 372 300 312 Z','#57AEE6')+pa('M300 312 C286 350 262 390 266 428 Q272 462 306 479 A56 56 0 0 1 244 424 C244 398 260 372 300 312 Z','#3F8FD0')+el(326,424,12,20,'#D3EEFC',-18),'#3E86BC'))
R=random.Random(4)
b=rr(0,0,600,800,0,'#24325E')+diag(120,'#31427A',4,.9)+''.join(spark(i*120+(60 if j%2 else 0),j*60,(17,10)[(i+j)%2],'#F2C75C',(.95,.7)[(i+j)%2]) for j in range(15) for i in range(6))+fr('#F2C75C',8)+fr('#F2C75C',3,34)
C['ramadan/card_back_ramadan']=clip(R1,b+med(112,'#E9B949','#2B3A67',crescent(290,400,66)+g(fstar(20,'#E9B949','#F7D67C'),344,362)+''.join(spark(x,y,7,'#F7D67C') for x,y in ((236,330),(366,444),(230,450))),'#A9763A'))
# the matching game's name card: the name stands on the left, so the pattern is towards the right and faint
b=rr(0,0,600,240,0,'#FFF7E6')
for j in range(7):
    for i in range(9):
        x,y=286+i*40+(20 if j%2 else 0),j*40; o=round(max(0,min(1,(x-280)/260))*.6,2)
        if o>.03: b+=star8(x,y,13,'#F0D9A6',o)+ci(x,y,4,'#FFF7E6',o)
C['match/name_card_bg']=b+pa('M600 240 H360 Q520 226 600 120 Z','#F6E3BD',.55)
