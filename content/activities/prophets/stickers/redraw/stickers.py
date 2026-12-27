# The 25 stickers of the Prophets' trail: symbols, places, animals and objects only. No person or figure, ever.
from base import *
import things
from masjid import bigdome,moonfin,star_band,crescent
S={}
CIR='M36 256 a220 220 0 1 0 440 0 a220 220 0 1 0 -440 0 Z'
def st(art,sky,lite,ground=None,back='',sparks=(),sc='#FFFFFF'): # the gold frame with a small scene in it; ground: (light,dark,top)
    s=pa(CIR,sky)+ci(256,240,166,lite)+back
    if ground:
        y=ground[2] if len(ground)>2 else 372
        s+=pa(f'M0 {y+6} Q128 {y-14} 256 {y} T512 {y-4} V512 H0 Z',ground[0])+pa(f'M0 {y+50} Q128 {y+32} 256 {y+46} T512 {y+40} V512 H0 Z',ground[1])
    s+=''.join(spark(x,y,r,sc,.95) for x,y,r in sparks)
    o=lambda r,c,w:f'<circle cx="256" cy="256" r="{r}" fill="none" stroke="{c}" stroke-width="{w}"/>'
    ring=o(231,'#C99231',30)+o(230,'#E9B949',18)+f'<path d="M280 29 A228 228 0 0 1 482 236" fill="none" stroke="#FBE39A" stroke-width="8" stroke-linecap="round"/>'+o(217,'#B8812B',4)
    return clip(CIR,s+art)+ring
P=((112,176,13),(396,150,11),(420,236,8)); DAY=('#BFE0F4','#DDF0FA'); EVE=('#2B3A67','#3C4F87'); WARM=('#F9DDB4','#FDEFD2'); GRN=('#A8D48C','#8FC274'); SND=('#F0DCAE','#E0C287'); SEA=('#6FB7DE','#4F9BCB'); NGR=('#23305A','#1B264A')
shd=lambda w=110,y=404,x=256:el(x,y,w,12,'#000000',0,.14)
def bg_tree(x,y,h): return g(things.tree(h),x,y)
# 1 Adam: the tree in the garden
T=ln('M256 408 V268',"#8F5F36",44)+ln('M262 408 V270','#B07A4A',22)+ln('M256 312 L196 262 M256 300 L318 250','#8F5F36',20)
for x,y,r,c in ((170,226,66,'#3F9150'),(338,222,68,'#3F9150'),(256,158,86,'#3F9150'),(214,232,58,'#3F9150'),(300,236,56,'#3F9150'),(184,212,58,'#56AE62'),(346,204,54,'#56AE62'),(268,142,72,'#56AE62'),(262,224,54,'#56AE62'),(290,122,38,'#7CC97F'),(360,190,26,'#7CC97F'),(204,196,26,'#7CC97F')): T+=ci(x,y,r,c)
fl=''.join(g(things.flower(h,c),x,y) for x,y,h,c in ((122,412,46,'#EE7F97'),(160,432,40,'#F6C445'),(362,430,42,'#9B7BD6'),(398,410,48,'#EE7F97')))
S['tree']=st(shd(90,410)+T+fl,*DAY,GRN,sparks=P)
# 2 Idris: a star over a high place
mt=shape('M70 470 L170 296 Q186 270 202 288 L222 306 L256 222 Q270 204 286 226 L330 300 Q344 286 358 304 L450 470 Z','#8E98A6',pa('M60 470 L170 290 L190 292 L226 330 L262 214 L268 280 L238 350 L262 400 L230 480 Z','#6F7988')+pa('M270 206 L292 230 L334 306 L306 350 L290 290 Z','#A9B2BE')+pa('M222 306 L256 222 Q270 204 286 226 L308 266 L290 262 L278 286 L262 260 L244 300 L234 288 Z','#FFFFFF')+pa('M340 300 L390 370 L380 400 L350 350 Z','#A9B2BE'))
S['star_mountain']=st(''.join(f'<circle cx="264" cy="134" r="{r}" fill="#FFD66B" fill-opacity="{o}"/>' for r,o in ((104,.14),(78,.18)))+mt+g(fstar(46,'#E9B949','#F9DC86'),264,136),*EVE,None,sparks=((124,190,12),(404,196,10),(168,120,8),(372,110,7),(92,268,7),(428,276,8)),sc='#F7D67C')
# 3 Nuh: the ark on the water
wv=lambda y,c,o=1,a=0:pa(f'M{a-40} {y} '+' '.join(f'q32 -24 64 0 t64 0' for _ in range(5))+f' V520 H{a-40} Z',c,o)
ark=clip('M90 60 H430 V247 H90 Z',use('wonders-of-water/water_ark',256,256))
S['ark']=st(cloud(120,150,.7)+cloud(400,176,.55)+wv(330,'#8CCBE8',1,-30)+g(ark,256-256*1.06,96,1.06)+wv(364,'#6FB7DE',1,-8)+wv(404,'#4F9BCB',1,-52)+''.join(ln(f'M{x} {y} q14 -10 28 0','#D3EEFC',6,.9) for x,y in ((140,392),(330,388),(230,436))),*DAY)
# 4 Hud: the strong wind over the desert
def gust(d,c,w): return ln(d,c,w)
wind=gust('M0 168 H300 Q352 168 352 128 Q352 96 320 96 Q292 96 292 122','#5E8FD9',24)+gust('M0 228 H378 Q430 228 430 270 Q430 304 394 304 Q366 304 366 278','#7FB0EA',24)+gust('M0 288 H258 Q304 288 304 326 Q304 354 274 354 Q250 354 250 332','#5E8FD9',20)+ln('M90 162 H290 M150 222 H370 M70 283 H250','#D3E6FB',7)
S['wind']=st(wind+''.join(ci(x,y,r,'#D9B877') for x,y,r in ((108,344,6),(150,362,5),(186,330,6),(340,350,6),(392,346,5),(424,360,6),(214,372,5)))+g(leafp(30,10,'#8FC274',70),128,206)+g(leafp(30,10,'#6DB05C',110),318,196),'#CFE6F6','#E6F3FB',('#EBCB8C','#DDB56C',392),back=pa('M40 420 Q150 330 260 400 Q360 320 490 410 V512 H40 Z','#F3DDAE'))
# 5 Salih: the she-camel, no saddle
import importlib.util
sp=importlib.util.spec_from_file_location('zs','zoosprites.py'); zs=importlib.util.module_from_spec(sp); sp.loader.exec_module(zs)
S['she_camel']=st(g(zs.camel('#F0D3A0','#CDA468','#FBE9C6','#A87A46',False),256-256*.74-4,256-256*.74+36,.74),'#8CC8EC','#B5DDF4',SND,back=pa('M20 400 L60 300 H100 L116 260 H170 L186 320 L210 400 Z','#DDA36C')+pa('M20 400 L60 300 H76 L60 400 Z','#C98B55')+pa('M330 400 L352 310 H400 L420 270 H490 V400 Z','#DDA36C')+pa(arch(118,316,34,60),'#A96F42'))
# 6 Ibrahim: the fire that turned cool
F=lambda k,c:g(pa('M0 0 C-92 -8 -108 -96 -62 -150 C-58 -118 -44 -106 -30 -110 C-44 -180 -4 -226 22 -258 C22 -206 64 -186 82 -128 C92 -140 92 -152 90 -166 C126 -108 104 -8 0 0 Z',c),256,392,k)
logs=ln('M156 412 L352 380','#8F5F36',34)+ln('M160 380 L356 412','#B07A4A',34)+ln('M166 376 L346 405','#CF9A66',9)+ci(156,412,17,'#E3BE8C')+ci(357,412,17,'#E3BE8C')+ci(357,412,8,'#B07A4A')
S['cool_fire']=st(''.join(f'<circle cx="256" cy="280" r="{r}" fill="#FFFFFF" fill-opacity="{o}"/>' for r,o in ((160,.3),(120,.3)))+shd(130,420)+F(1.06,'#3F78D0')+F(.8,'#5E9BEA')+F(.54,'#A9D2FA')+F(.28,'#FFFFFF')+logs+''.join(g(things.flower(38,c),x,440) for x,c in ((120,'#EE7F97'),(392,'#F6C445'))),'#CDE8F3','#E3F4FA',GRN,sparks=((126,214,15),(392,196,14),(374,274,9),(142,292,9),(196,134,9)))
# 7 Lut: a lantern at night
def lan():
    s=f'<circle cx="256" cy="116" r="24" fill="none" stroke="#E9B949" stroke-width="10"/>'+pa('M190 196 Q200 146 256 138 Q312 146 322 196 Z','#C48F2E')+pa('M256 138 Q312 146 322 196 H250 Z','#E9B949')+rr(176,190,160,22,9,'#E9B949')+rr(176,190,46,22,9,'#C48F2E')
    s+=pa('M190 212 H322 L336 362 H176 Z','#FFE9A6')+pa('M190 212 H220 L212 362 H176 Z','#F6C96A')+el(256,300,46,58,'#FFF6D2')+pa('M256 236 C282 278 288 300 286 312 A30 30 0 0 1 226 312 C224 298 236 274 256 236 Z','#FF9A3D')+pa('M256 276 C268 296 271 306 270 314 A14 14 0 0 1 242 314 C241 306 246 294 256 276 Z','#FFE08A')
    return s+''.join(ln(f'M{a} 214 L{b} 360','#C48F2E',9) for a,b in ((192,179),(320,333)))+rr(160,356,192,26,10,'#E9B949')+rr(160,356,56,26,10,'#C48F2E')
S['lantern']=st(''.join(f'<circle cx="256" cy="290" r="{r}" fill="#FFC56B" fill-opacity="{o}"/>' for r,o in ((178,.14),(136,.18),(100,.22)))+shd(100,390)+lan()+crescent(394,150,30),*EVE,NGR,sparks=((118,176,12),(150,116,8),(348,96,8),(434,232,8),(88,258,8)),sc='#F7D67C')
# 8 Ismail: the Kaaba
S['kaaba']=st(rr(96,388,320,20,8,'#FFFFFF')+rr(96,398,320,12,6,'#D9DEE6')+g(kaaba(254),256,386),*WARM,('#EFE8DA','#DCD2BE'),sparks=P)
# 9 Ishaq: a dish for guests
S['dish']=st(el(256,408,210,58,'#8F5F36')+el(256,396,210,56,'#B07A4A')+el(256,392,184,44,'#C98F5A')+use('sunnah-kitchen/dish_guest_meal',250,262,.82)+''.join(ln(f'M{x} {y} q-14 -18 0 -36 q14 -18 0 -36','#FFFFFF',8,.9) for x,y in ((206,176),(252,164),(298,176))),'#DCEBCB','#EEF6E3')
# 10 Ya'qub: the family tree
ft=ln('M256 416 C250 350 254 300 256 176','#8F5F36',34)+ln('M262 414 C256 350 260 300 261 180','#B07A4A',14)+ln('M256 340 C210 330 170 310 142 268 M256 330 C300 322 342 304 370 264 M256 262 C224 250 196 226 184 184 M256 258 C290 246 316 224 330 180','#8F5F36',17)
hl=lambda x,y,r,c,d,l:shape(f'M{x-r} {y} a{r} {r} 0 1 0 {2*r} 0 a{r} {r} 0 1 0 {-2*r} 0 Z',c,pa(f'M{x-r} {y-r} Q{x-r*.6} {y+r*.6} {x+r} {y+r*.5} V{y+r} H{x-r} Z',d,.8)+el(x+r*.25,y-r*.4,r*.36,r*.2,l,10))
ft+=''.join(hl(x,y,r,*c) for x,y,r,c in ((256,132,46,('#5BB868','#3F9150','#A5DDA2')),(178,164,38,('#7CC97F','#56AE62','#C2EBBE')),(336,160,38,('#7CC97F','#56AE62','#C2EBBE')),(132,250,40,('#5BB868','#3F9150','#A5DDA2')),(380,248,40,('#5BB868','#3F9150','#A5DDA2'))))
ft+=''.join(leafp(32,9,c,a,x,y) for x,y,a,c in ((214,322,-60,'#56AE62'),(300,314,60,'#7CC97F'),(222,238,-50,'#7CC97F'),(292,236,52,'#56AE62')))
S['family_tree']=st(shd(80,416)+ft,'#FBE3BE','#FFF2D9',GRN)
# 11 Yusuf: the well
S['well']=st(shd(130,418)+use('hajj/zamzam_well',256,272,.6),*WARM,SND,back=g(palm(150),112,404)+g(palm(120),410,400,1,0,True))
# 12 Ayyub: the healing spring
W1='#57AEE6'
spg=el(256,396,168,40,'#8E98A6')+el(256,390,150,32,'#3F8FD0')+el(256,388,134,26,W1)
spg+=pa('M206 392 C222 340 214 296 196 262 C214 268 226 280 234 296 C230 250 240 206 258 164 C272 208 282 250 278 298 C286 280 300 268 320 262 C300 298 292 342 308 392 Z','#3F8FD0')+pa('M222 392 C238 340 236 300 222 276 C238 286 244 302 246 320 C244 268 248 230 260 190 C268 232 270 268 266 322 C272 302 282 286 298 276 C284 304 280 344 292 392 Z',W1)+pa('M244 390 C254 340 252 280 260 226 C264 284 262 340 270 390 Z','#D3EEFC')
dr=lambda x,y,r,c:pa(f'M{x} {y-r*1.6} C{x+r*.9} {y-r*.3} {x+r} {y} {x+r} {y+r*.3} A{r} {r} 0 0 1 {x-r} {y+r*.3} C{x-r} {y} {x-r*.9} {y-r*.3} {x} {y-r*1.6} Z',c)
spg+=''.join(dr(x,y,r,W1) for x,y,r in ((168,236,14),(350,232,15),(204,186,11),(312,176,12),(140,300,10),(376,306,10),(258,132,11)))+el(256,396,62,11,'#D3EEFC')+el(166,388,24,5,'#A9DDF5')+el(346,388,24,5,'#A9DDF5')
spg+=''.join(g(things.rock(w),x,y) for x,y,w in ((106,422,74),(170,436,64),(340,438,68),(406,420,76)))
S['spring']=st(spg,*DAY,GRN,back=g(things.bush(110),96,372)+g(things.bush(120),418,372),sparks=((112,196,12),(404,190,11)))
# 13 Shu'ayb: the fair scales
def pan_(x): return ln(f'M{x} 190 L{x-54} 296 M{x} 190 L{x+54} 296','#A9763A',6)+pa(f'M{x-68} 294 H{x+68} Q{x+58} 344 {x} 344 Q{x-58} 344 {x-68} 294 Z','#E9B949')+pa(f'M{x-68} 294 H{x-34} Q{x-30} 330 {x} 344 Q{x-58} 344 {x-68} 294 Z','#C48F2E')+rr(x-72,288,144,13,6,'#F7D67C')
gr=lambda x:''.join(ci(x+a,b,13,c)+ci(x+a+3,b-4,5,'#FFFFFF',.5) for a,b,c in ((-28,280,'#D9762E'),(0,278,'#F29A4A'),(28,280,'#D9762E'),(-14,260,'#F29A4A'),(14,260,'#D9762E')))
S['scales']=st(shd(96,416)+gr(142)+gr(370)+pan_(142)+pan_(370)+rr(244,140,24,256,8,'#8F5F36')+rr(256,140,12,256,6,'#B07A4A')+pa('M176 414 Q180 384 256 380 Q332 384 336 414 Z','#8F5F36')+pa('M256 380 Q332 384 336 414 H250 Z','#B07A4A')+ln('M142 190 Q200 172 256 176 Q312 172 370 190','#8F5F36',20)+ln('M150 184 Q200 168 256 171 Q312 168 362 184','#C98F5A',7)+ci(256,150,26,'#C48F2E')+ci(260,146,18,'#F7D67C')+ci(142,190,9,'#E9B949')+ci(370,190,9,'#E9B949'),'#D3E8DD','#E8F4EC',SND)
# 14 Musa: the staff, standing in the sand by the sea
sf='M216 424 L282 172 C300 112 262 84 232 104 C222 112 218 122 220 134'
S['staff']=st(el(218,426,60,12,'#C9A25F')+ln(sf,'#7A4E30',36)+ln(sf,'#A8703F',24)+ln('M226 404 L287 176 C294 146 286 126 272 116','#D3A06C',8)+''.join(ln(f'M{x-13} {y-3} L{x+13} {y+4}','#7A4E30',7) for x,y in ((236,348),(256,272),(275,198))),'#CDE8F3','#E3F4FA',('#F0DCAE','#E0C287',396),back=wv(306,'#8CCBE8',1,-20)+wv(344,'#6FB7DE',1,-52)+''.join(ln(f'M{x} {y} q14 -10 28 0','#E6F6FD',6) for x,y in ((96,336),(376,330),(140,374),(360,376))),sparks=((136,196,14),(388,196,12),(352,130,9)))
# 15 Harun: two stars together
S['two_stars']=st(''.join(f'<circle cx="256" cy="256" r="{r}" fill="#FFD66B" fill-opacity="{o}"/>' for r,o in ((176,.12),(136,.14)))+g(fstar(96,'#E0A93B','#F9DC86'),194,222,1,-10)+g(fstar(84,'#E9B949','#FBE6A0'),332,300,1,12),*EVE,None,sparks=((352,150,15),(140,360,14),(410,200,9),(98,170,9),(236,398,9),(290,108,8),(424,356,7)),sc='#F7D67C')
# 16 Dhul-Kifl: the hourglass
GL='M176 134 H336 C336 212 278 232 278 262 C278 292 336 312 336 390 H176 C176 312 234 292 234 262 C234 232 176 212 176 134 Z'
S['hourglass']=st(shd(120,424)+pa(GL,'#EAF6FD')+clip(GL,pa('M170 196 Q256 178 342 196 L340 236 L262 268 H250 L172 236 Z','#EDB74B')+pa('M170 196 Q200 188 228 187 Q226 240 250 268 L172 236 Z','#D99A34')+rr(251,250,10,130,4,'#EDB74B')+pa('M160 400 Q190 340 256 318 Q322 340 352 400 Z','#EDB74B')+pa('M160 400 Q190 340 256 318 Q216 352 214 400 Z','#D99A34')+pa('M312 140 H326 C326 196 300 214 288 230 C296 208 312 190 312 140 Z','#FFFFFF',.9)+pa('M312 390 H326 C326 336 300 314 288 298 C296 320 312 336 312 390 Z','#FFFFFF',.7))+''.join(rr(x,126,18,276,7,c) for x,c in ((146,'#8F5F36'),(348,'#B07A4A')))+''.join(rr(128,y,256,30,12,'#B07A4A')+rr(128,y,72,30,12,'#8F5F36')+rr(210,y+5,150,7,3,'#D3A06C') for y in (102,394)),'#E3DAF3','#F1ECFA',('#CFC2E8','#B9A8DB'))
# 17 Dawud: the iron armour (a coat of rings, on nobody)
AR='M196 126 Q256 164 316 126 L398 168 Q424 190 432 262 L366 282 L352 238 V390 Q256 418 160 390 V238 L146 282 L80 262 Q88 190 114 168 Z'
rings=''.join(f'<circle cx="{70+i*26+(13 if j%2 else 0)}" cy="{124+j*21}" r="11" fill="none" stroke="#DDE3EB" stroke-width="5"/>' for j in range(14) for i in range(15))
S['armour']=st(shd(110,420)+shape(AR,'#8D97A6',rings+pa('M60 100 H200 Q196 260 214 420 H60 Z','#5F6979',.35)+pa('M160 306 H352 V336 H160 Z','#A8703F')+pa('M160 306 H200 V336 H160 Z','#8F5F36'))+ln('M196 126 Q256 164 316 126','#E9B949',15)+ln('M162 390 Q256 416 350 390','#E9B949',13)+ln('M82 262 L146 281 M430 262 L366 281','#E9B949',12)+rr(232,300,48,42,9,'#C48F2E')+rr(238,300,42,36,8,'#F2C75C')+rr(248,310,20,16,4,'#A8703F'),'#CFE1F4','#E5F0FA',('#B7D3A0','#9DBF85'))
# 18 Sulayman: the crown, on a cushion
CR='M126 172 L190 246 L256 128 L322 246 L386 172 L366 326 H146 Z'
S['crown']=st(shd(150,418)+pa('M104 372 Q96 336 134 338 Q256 326 378 338 Q416 336 408 372 Q416 416 378 410 Q256 424 134 410 Q96 416 104 372 Z','#C9486A')+pa('M104 372 Q96 336 134 338 L180 335 Q150 372 178 413 L134 410 Q96 416 104 372 Z','#A8375A')+ci(106,372,13,'#F2C75C')+ci(406,372,13,'#F2C75C')+f'<path d="{CR}" fill="#E9B949" stroke="#E9B949" stroke-width="12" stroke-linejoin="round"/>'+clip(CR,pa('M120 160 L150 330 H200 L182 230 Z','#C48F2E')+pa('M256 128 L322 246 L300 300 L262 200 Z','#F7D67C')+pa('M386 172 L366 326 H346 Z','#F7D67C'))+rr(138,306,236,38,12,'#C48F2E')+rr(170,306,204,38,12,'#D9A33F')+ci(256,325,15,'#D2574B')+ci(260,320,5,'#F5B4AA')+''.join(ci(x,325,11,c)+ci(x+3,321,4,'#FFFFFF',.6) for x,c in ((196,'#4574BC'),(316,'#4574BC')))+''.join(ci(x,y,r,'#E9B949')+ci(x+3,y-3,r*.55,'#FBE39A') for x,y,r in ((126,168,18),(256,122,20),(386,168,18)))+ci(256,250,14,'#3FA38E')+ci(260,245,5,'#C4EDE4'),'#E6D6EE','#F4EAF8',sparks=((116,240,11),(398,242,13),(330,134,11),(180,140,9)))
# 19 Ilyas: a lit oil lamp
LB='M130 292 Q128 262 176 258 H300 Q344 258 392 226 Q420 214 420 238 Q396 344 300 360 H196 Q138 350 130 292 Z'
S['lamp']=st(''.join(f'<circle cx="402" cy="178" r="{r}" fill="#FFC56B" fill-opacity="{o}"/>' for r,o in ((150,.16),(104,.2),(66,.28)))+shd(110,416)+f'<path d="M150 276 C84 258 74 334 148 326" fill="none" stroke="#9A5B34" stroke-width="20" stroke-linecap="round"/>'+shape(LB,'#C87A48',pa('M120 250 H190 Q176 320 240 366 H120 Z','#9A5B34')+el(312,284,60,13,'#E8A877',-14))+rr(206,352,88,30,8,'#9A5B34')+rr(180,378,140,26,11,'#C87A48')+rr(180,378,44,26,11,'#9A5B34')+pa('M186 260 Q190 226 238 224 Q286 226 290 260 Z','#B06838')+pa('M238 224 Q286 226 290 260 H236 Z','#DB9160')+ci(238,216,14,'#E9B949')+star_band(196,296,96,24,('#E9B949','#C48F2E'),4)+pa('M404 112 C436 162 440 184 436 202 A33 33 0 0 1 370 202 C366 182 382 156 404 112 Z','#FF9A3D')+pa('M404 154 C420 180 422 192 420 204 A17 17 0 0 1 386 204 C384 192 392 178 404 154 Z','#FFE9A6'),'#3A4678','#4C5C96',('#2C3866','#232D55'),sparks=((120,180,12),(196,120,10),(270,150,8),(94,244,7)),sc='#F7D67C')
# 20 Al-Yasa': a bright star
rays=''.join(g(pa('M-13 -112 L0 -206 L13 -112 Z','#FFE08A',.55 if i%2 else .85),256,250,1 if i%2==0 else .88,i*36) for i in range(10))
S['bright_star']=st(''.join(f'<circle cx="256" cy="250" r="{r}" fill="#FFD66B" fill-opacity="{o}"/>' for r,o in ((190,.14),(146,.2),(116,.26)))+rays+g(fstar(116,'#E9B949','#FBE39A'),256,252),'#5B4B9A','#6E5EB0',('#46397F','#392E6B',404),sparks=((110,160,12),(404,164,11),(96,330,9),(416,330,10)),sc='#FFF3D6')
# 21 Yunus: the whale
S['whale']=st(wv(352,'#8CCBE8',1,-30)+use('wonders-of-water/water_whale',260,246,.8)+wv(380,'#6FB7DE',1,-8)+wv(420,'#4F9BCB',1,-52)+''.join(ln(f'M{x} {y} q14 -10 28 0','#D3EEFC',6,.9) for x,y in ((130,404),(340,402),(236,446))),*DAY,back=cloud(120,160,.6)+cloud(404,150,.5))
# 22 Zakariyya: the mihrab with a lamp
S['mihrab']=st(rr(0,0,512,412,0,'#EFE3CC')+rr(0,96,512,26,0,'#2F8E88')+''.join(star8(20+i*38,109,10,'#FFF3D6') for i in range(14))+pa(arch(122,140,268,274,146),'#C48F2E')+pa(arch(130,140,260,274,142),'#F2C75C')+pa(arch(146,160,228,254,122),'#23736E')+clip(arch(146,160,228,254,122),pa('M140 160 H200 V416 H140 Z','#1B5D59',.7)+''.join(star8(146+38*i+(19 if j%2 else 0),176+j*26,10,'#57AFA6',.75) for i in range(7) for j in range(5)))+pa(arch(178,218,164,196,88),'#F7E7C4')+pa(arch(200,240,120,174,66),'#FFF6E0')+g(lamp(150),256,160)+pa('M0 408 H512 V512 H0 Z','#C9675B')+pa('M0 408 H512 V424 H0 Z','#D8C5A2')+pa('M0 458 Q256 440 512 458 V512 H0 Z','#B4524A'),'#F3E2C2','#FBF0DA')
# 23 Yahya: a scroll, with marks and no letters
S['scroll']=st(shd(130,426)+pa('M150 132 H362 V390 H150 Z','#FFF3D6')+pa('M150 132 H190 V390 H150 Z','#EBD7AC')+''.join(ln(f'M{a} {y} H{b}','#C9A66A',11) for a,b,y in ((206,332,208),(206,316,242),(206,332,276),(206,300,310)))+star8(268,344,16,'#E9B949')+star8(268,172,14,'#E9B949')+''.join(rr(128,y,256,40,18,'#E3C88E')+rr(128,y,64,40,18,'#C9A66A')+rr(200,y+7,160,8,4,'#F7E7C4')+''.join(rr(x,y+6,26,28,8,'#8F5F36')+ci(x+(4 if x<200 else 22),y+20,13,'#B07A4A') for x in (106,380)) for y in (106,376)),'#CFE3D2','#E6F1E6',GRN,back=''.join(g(things.bush(110),x,384) for x in (90,424)))
# 24 'Isa: the cradle, empty: only a blanket
S['cradle']=st(shd(140,424)+f'<path d="M112 396 Q256 456 400 396" fill="none" stroke="#8F5F36" stroke-width="22" stroke-linecap="round"/>'+f'<path d="M130 398 Q256 446 390 394" fill="none" stroke="#C98F5A" stroke-width="8" stroke-linecap="round"/>'
 +pa('M118 262 Q112 150 196 146 Q214 146 212 176 L206 290 H124 Z','#8F5F36')+pa('M134 262 Q130 168 194 164 L190 290 H140 Z','#B07A4A')+star8(164,216,15,'#E9B949')
 +pa('M136 268 Q200 236 258 262 Q320 238 382 268 L380 300 H138 Z','#EAF3FB')+pa('M136 268 Q200 236 258 262 Q222 268 214 300 H138 Z','#C9DCEE')
 +pa('M116 282 H396 L374 402 H140 Z','#B07A4A')+pa('M116 282 H176 L186 402 H140 Z','#8F5F36')+''.join(ln(f'M{a} 306 L{b} 392','#8F5F36',7) for a,b in ((222,226),(270,268),(318,312),(362,350)))+rr(104,272,304,24,11,'#D3A06C')+rr(104,272,84,24,11,'#A8703F')
 +pa('M250 266 H376 L366 352 Q344 366 324 350 Q304 368 284 350 Q266 362 256 346 Z','#7FB0EA')+pa('M250 266 H282 L288 352 Q266 362 256 346 Z','#5E8FD9')+''.join(star8(x,y,12,'#FFFFFF') for x,y in ((318,296),(350,322),(306,332))),'#FBE3BE','#FFF2D9',GRN,back=g(palm(230),410,398),sparks=((116,130,0),(290,150,13),(252,196,9)))
# 25 Muhammad (peace be upon him): the open Quran on its stand, plain pages
def quran():
    s=''.join(f'<circle cx="256" cy="220" r="{r}" fill="#FFE08A" fill-opacity="{o}"/>' for r,o in ((180,.28),(134,.34)))+shd(120,430); W='#8F5F36','#B07A4A','#D3A06C'
    for q in (-1,1): s+=pa(f'M{256+q*130} 428 L{256+q*92} 428 L{256-q*60} 306 L{256-q*26} 284 Z',W[0 if q<0 else 1])+pa(f'M{256+q*130} 428 L{256+q*118} 428 L{256-q*38} 292 L{256-q*26} 284 Z',W[1 if q<0 else 2],.8)
    for q in (-1,1):
        s+=pa(f'M256 336 L{256+q*166} 258 L{256+q*174} 276 L256 360 Z',W[0 if q<0 else 1])+pa(f'M256 322 L{256+q*168} 236 L{256+q*173} 254 L256 346 Z','#23806A')
        s+=pa(f'M256 326 Q{256+q*76} 246 {256+q*166} 234 V120 Q{256+q*80} 128 256 200 Z','#E3CB9C')+pa(f'M256 316 Q{256+q*74} 236 {256+q*158} 222 V112 Q{256+q*76} 120 256 188 Z',('#F5E9CD','#FFFBF0')[q>0])
        s+=f'<path d="M{256+q*22} 288 Q{256+q*78} 226 {256+q*140} 210 V134 Q{256+q*78} 144 {256+q*22} 194 Z" fill="none" stroke="#E9B949" stroke-width="6" stroke-linejoin="round"/>'+star8(256+q*84,196,16,'#F2C75C')+ci(256+q*84,196,6,'#3FA38E')
    return s+pa('M250 186 H262 V320 L256 328 L250 320 Z','#DCC48F')+pa('M256 322 L268 380 L256 368 L245 384 Z','#D2574B')
S['quran']=st(quran(),'#BFDFD2','#D9EEE5',GRN,sparks=((112,166,0),(256,104,13),(196,88,8),(318,88,8)))
C={f'prophets/sticker_{n}':s for n,s in S.items()}
