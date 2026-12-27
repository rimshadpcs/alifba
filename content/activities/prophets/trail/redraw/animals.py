from base import *
import things
from art0 import ART,N
zs=N['zs']; eye=zs.eye; blush=zs.blush; leg=zs.leg; K=zs.K
C={}
def pair(back,front,k1=.6,p1=(-14,-10),k2=.66,p2=(178,166)): return g(back,*p1,k1)+g(front,*p2,k2)
cam=lambda a:zs.camel(*a,False)
CB=('#E3BD84','#C39A63','#F0D3A3','#99703F'); CF=('#DDB47A','#BC9058','#EBCB98','#8F6438')
bare=lambda s:s[s.index('/>')+2:] # without its shadow on the ground
C['pair_camels']=pair(bare(cam(CB)),bare(cam(CF)),.7,(-34,-46),.78,(122,144))
def sheep(dark=0):
    w,ws,wl=('#F7EEDF','#E0D0B6','#FFFDF7') if not dark else ('#EFE2CB','#D6C2A1','#FBF3E3'); fc,fd='#6B5344','#523D31'
    s=leg(168,330,446,28,fd,'#3A2A22')+leg(304,330,446,28,fd,'#3A2A22')+el(76,286,22,28,ws,20)
    puffs=[(112,296,52),(142,244,50),(194,214,52),(250,210,50),(300,238,48),(318,290,48),(288,336,46),(228,350,48),(166,346,48),(120,334,42)]
    s+=''.join(ci(x,y,r,ws if y>290 else w) for x,y,r in puffs)+el(214,282,112,84,w)+el(232,206,48,16,wl)+''.join(ln(f'M{x} {y} q12 -18 26 -2 q-4 14 -14 8',ws,7) for x,y in ((140,266),(190,246),(246,252),(166,314),(226,308),(278,292)))
    s+=leg(138,340,452,30,fc,'#3A2A22')+leg(276,340,452,30,fc,'#3A2A22')
    s+=pa('M316 176 Q346 142 386 156 Q414 166 430 206 Q452 226 446 252 Q436 280 398 276 Q352 272 332 236 Z',fc)+pa('M318 196 Q282 186 268 212 Q292 236 330 222 Z',fd)+pa('M314 202 Q292 198 280 212 Q298 224 322 214 Z','#B98B78')
    s+=''.join(ci(x,y,r,wl) for x,y,r in ((324,170,28),(352,150,28),(384,156,22)))
    return s+ci(394,204,17,'#FFFFFF')+ci(397,205,11,K)+ci(401,200,4,'#FFFFFF')+el(436,236,6,4.5,'#2E211B')+ln('M408 258 Q422 268 436 258','#2E211B',5)+blush(382,236)
C['pair_sheep']=pair(sheep(1),sheep(),.7,(-34,-44),.78,(128,140)); C['sheep']=g(sheep(),6,22)
def lion(male=True):
    c,d,l=('#E8B159','#C98F3C','#F7D592'); m,md='#A8602C','#8A4A1F'
    s=ln('M112 286 C54 290 34 236 58 196',d,15)+el(62,184,20,27,md if male else '#A8602C',16)
    s+=leg(186,320,452,36,d,'#A87430')+leg(330,320,452,36,d,'#A87430')
    B='M96 306 C90 236 150 212 224 216 H330 C384 220 398 268 386 324 C378 366 340 372 300 370 H164 C116 372 98 346 96 306 Z'
    s+=shape(B,c,pa('M80 330 Q230 376 400 320 V400 H80 Z',d,.5)+pa('M128 240 Q210 214 300 226 Q210 234 150 268 Z',l))+leg(144,322,456,38,c,l)+leg(292,322,456,38,c,l)
    x,y=366,186
    if male: s+=''.join(ci(x+98*math.cos(a),y+4+96*math.sin(a),32,md) for a in [i*math.pi/7 for i in range(14)])+ci(x,y+4,102,md)+''.join(ci(x+4+80*math.cos(a),y+80*math.sin(a),28,m) for a in [i*math.pi/6+.2 for i in range(12)])+ci(x+4,y,86,m)
    for q in (-1,1): s+=ci(x+q*50,y-50,23,c if male else c)+ci(x+q*50,y-48,13,'#F2B8A6')
    s+=el(x,y+4,66,62,c)+pa(f'M{x-60} {y+18} Q{x} {y+84} {x+60} {y+18} Q{x+48} {y+66} {x} {y+67} Q{x-48} {y+66} {x-60} {y+18} Z',d,.45)
    s+=el(x-16,y+30,24,19,'#FFF1D6')+el(x+16,y+30,24,19,'#FFF1D6')+pa(f'M{x-15} {y+10} H{x+15} Q{x+12} {y+24} {x} {y+27} Q{x-12} {y+24} {x-15} {y+10} Z','#7A3F2A')+ln(f'M{x} {y+26} V{y+34} M{x} {y+34} Q{x-10} {y+44} {x-19} {y+36} M{x} {y+34} Q{x+10} {y+44} {x+19} {y+36}','#7A3F2A',4.5)
    return s+eye(x-28,y-6,10.5)+eye(x+28,y-6,10.5)+blush(x-46,y+18,12)+blush(x+46,y+18,12)
C['pair_lions']=pair(lion(False),lion(),.7,(-22,-40),.8,(98,132))
C['pair_elephants']=pair(bare(zs.elephant()),bare(zs.elephant()),.7,(-26,-78),.78,(114,128))
def dv(d='#C8D6E8',l='#FFFFFF',w='#AFC3DC'): # a white dove standing, facing right; feet at 0,96
    s=''.join(ln(f'M{x} 52 V90 M{x-10} 94 L{x} 88 L{x+14} 94','#E98B3E',6) for x in (-4,18))
    s+=pa('M-66 20 L-138 0 L-126 22 L-142 42 L-64 46 Z',w)+pa('M-86 22 C-66 -26 -8 -42 24 -34 C30 -84 92 -88 98 -46 C102 -14 84 30 44 46 C4 62 -58 60 -86 22 Z',l)+pa('M-86 22 C-40 54 30 50 88 6 C74 34 60 40 44 46 C4 62 -58 60 -86 22 Z',d)
    s+=pa('M-78 8 C-50 -34 0 -36 24 -12 C10 30 -36 40 -78 8 Z',w)+ln('M-52 8 Q-20 20 8 -4 M-36 -8 Q-10 2 14 -12',l,5)+pa('M97 -54 L130 -42 L97 -30 Z','#F2A24A')
    return s+eye(70,-52,9)+blush(62,-32,10)
C['pair_birds']=g(dv(),196,150,1.3)+g(dv(),286,336,1.55)
C['whale']=use('wonders-of-water/water_whale',256,262,.96,0,True)
C['she_camel']=g(zs.camel('#F0D3A0','#CDA468','#FBE9C6','#A87A46',False),4,18)
def ant(): # facing right
    c,d,l='#6B3F2A','#4E2B1B','#9A6244'
    s=''.join(ln(q,d,15) for q in ('M214 268 L178 330 L190 396','M262 272 L262 340 L278 398','M300 262 L340 328 L332 396'))
    s+=''.join(ln(q,c,13) for q in ('M200 270 L146 322 L140 392','M246 276 L232 338 L226 400','M312 264 L372 316 L384 386'))
    s+=ln('M392 150 Q404 92 452 78 M362 142 Q352 90 388 58',d,12)+ci(454,78,13,c)+ci(390,57,13,c)
    s+=shape('M24 236 C24 172 78 142 134 150 C190 158 214 196 210 238 C206 288 158 312 108 304 C56 296 24 274 24 236 Z',c,pa('M10 250 Q110 326 224 230 V320 H10 Z',d,.7)+el(100,186,46,17,l,-14)+ln('M150 140 Q178 220 146 312 M100 140 Q120 230 88 312',d,6))
    s+=shape('M196 236 C200 200 236 188 268 194 C304 200 318 224 312 250 C304 284 270 290 240 284 C210 278 194 262 196 236 Z',c,pa('M180 260 Q250 292 330 250 V300 H180 Z',d,.7)+el(252,212,28,9,l,-6))
    s+=shape('M300 200 C304 148 350 132 392 144 C436 156 456 194 446 234 C436 272 398 288 358 278 C318 268 298 240 300 200 Z',c,pa('M290 240 Q380 296 460 220 V300 H290 Z',d,.6)+el(356,164,32,11,l,-14))
    return s+ci(396,200,25,'#FFFFFF')+ci(402,202,16,K)+ci(408,195,6,'#FFFFFF')+ln('M398 246 Q418 256 432 240','#2E1A10',6)+blush(364,240,16)
C['ant']=g(ant(),12,26)
def cbird(): # a bird shaped from clay, on a little lump of clay
    c,d,l='#C98553','#A3653A','#E3AA7C'
    s=el(250,452,130,14,'#000000',0,.12)+pa('M150 448 Q160 410 250 408 Q340 410 352 448 Z',d)+pa('M196 412 Q270 402 330 424 Q346 434 352 448 H230 Z',c)+ln('M224 372 V414 M274 372 V414',d,16)
    s+=pa('M116 262 L28 206 L38 262 L22 306 L112 318 Z',d)+shape('M86 290 C104 214 186 178 262 190 C272 104 414 92 424 184 C432 262 376 350 288 376 C196 398 96 370 86 290 Z',c,pa('M70 310 Q230 392 430 220 V420 H70 Z',d,.55)+pa('M286 150 Q330 112 392 138 Q340 134 300 170 Z',l))
    s+=pa('M108 268 C152 204 236 206 274 246 C250 316 164 332 108 268 Z',d)+pa('M126 262 C160 218 226 218 256 246 C232 292 166 304 126 262 Z',l)+ln('M150 258 Q190 284 226 246 M172 236 Q200 250 222 234',d,7)+pa('M418 160 L488 192 L418 214 Z','#E0A05F')+pa('M420 188 L488 192 L418 214 Z',d)
    return s+eye(362,172,14)+blush(338,214,17)+''.join(ci(x,y,4,d) for x,y in ((300,300),(326,276),(256,340),(214,346)))
C['clay_bird']=cbird()
def donkeyload():
    s=zs.donkey(); return s
C['people_marker']='' # filled below
def load(): # a donkey with bundles and a rolled mat, on the way: no people
    return (g(sheep(),-34,250,.46)+g(zs.donkey()+pa('M140 238 Q206 216 288 226 L296 262 Q214 280 138 262 Z','#C9574A')+pa('M138 252 Q214 270 295 252 L296 262 Q214 280 138 262 Z','#F2C75C')
      +pa('M132 238 Q120 176 172 170 Q222 176 214 240 Z','#D9A86A')+pa('M132 238 Q120 176 172 170 Q150 206 160 242 Z','#B98548')+pa('M208 236 Q204 164 254 160 Q300 170 290 232 Z','#7DA7D9')+pa('M208 236 Q204 164 254 160 Q230 200 238 236 Z','#5B86BE')+rr(150,140,132,38,19,'#E9C98C')+rr(150,140,40,38,19,'#C9A062')+ln('M172 138 V178 M258 138 V178','#A8453B',7),138,96,.78))
C['people_marker']=g(load(),40,24,.9)
C['clay_bird']=cbird()
