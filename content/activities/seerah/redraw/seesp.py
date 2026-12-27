# The Seerah's small things that were still drawn in code: 512 x 512, foot at y 474, like the trail's pictures.
# The cloak and the masjid's parts have their own shapes (see SIZE).
from base import *
import things as T, objects as O, places as P
from objects import shape
from gates import lin,rad,glow,spark,heart,kaaba
from land import house as mudhouse, palmk
import land
C={}; SIZE={}
W=('#8F5F36','#B07A4A','#D3A06C'); ROCK=('#8B8175','#ABA090','#CBC1B2')
sh=lambda w=220,y=474,x=256:el(x,y,w,15,'#000000',0,.13)
# the boat the child sails: two sails, nobody aboard. It sits in the water at y 372
def boat():
    s=rr(249,24,15,300,7,W[0])
    s+=shape('M274 40 Q430 150 436 290 H274 Z','#FFF8E6',pa('M274 40 Q330 170 316 290 H266 V40 Z','#F1DFBB')+pa('M260 206 H450 V240 H260 Z','#3FA39B')+pa('M260 206 H308 Q312 224 312 240 H260 Z','#2F8A83'))
    s+=shape('M239 74 Q120 180 108 290 H239 Z','#FFF8E6',pa('M239 74 Q206 180 208 290 H250 V74 Z','#F1DFBB')+pa('M90 206 H250 V240 H90 Z','#3FA39B')+pa('M206 206 H250 V240 H204 Z','#2F8A83'))
    s+=pa('M264 20 L322 36 L264 54 Z','#E9574A')+ln('M112 300 H434','#8F5F36',9)
    s+=shape('M34 312 Q256 340 478 312 Q470 404 396 436 H122 Q46 404 34 312 Z',W[1],pa('M20 300 H138 Q128 390 196 450 H20 Z',W[0])+ln('M30 352 Q256 380 484 352',W[0],7)+ln('M40 384 Q256 410 474 384',W[0],7)+ln('M300 408 q50 -4 96 -20','#C9935C',7))
    s+=ln('M38 316 Q256 344 474 316',W[2],19)+''.join(ci(x,y,9,'#FFE3A6') for x,y in ((190,366),(256,369),(322,366)))
    # the water in front of the hull
    # it sits in the water: nothing below the ripple is drawn, so any river shows through, by day or by night
    wave='Q60 398 100 414 T180 414 T260 414 T340 414 T420 414 T492 414'
    s=clip(f'M0 0 H512 V414 L492 414 Q460 430 420 414 T340 414 T260 414 T180 414 T100 414 T20 414 L0 414 Z',s)+ln(f'M20 414 {wave}','#D5EEFA',10)+ln('M96 442 q34 -12 66 0 M330 446 q30 -12 60 0','#D5EEFA',8,.8)
    return s
C['river_boat']=boat()
# a wooden dock coming out from the far bank: the water's edge is at y 318
def dock():
    s=''
    for x in (168,344): s+=rr(x-12,214,24,46,6,W[0])
    for x in (92,420): s+=rr(x-18,330,36,96,8,W[0])+rr(x-3,330,18,96,6,W[1])+f'<ellipse cx="{x}" cy="426" rx="36" ry="10" fill="none" stroke="#D5EEFA" stroke-width="6"/>'
    s+=pa('M156 224 H356 L470 356 H42 Z',W[1])
    q=random.Random(2); t=[0,.17,.35,.54,.76,1]
    for i in range(5):
        a,b=t[i],t[i+1]; s+=pa(f'M{156-114*a:.0f} {224+132*a:.0f} H{356+114*a:.0f} L{356+114*b:.0f} {224+132*b:.0f} H{156-114*b:.0f} Z',('#BC8653','#B07A4A','#C48F5C','#B07A4A','#C08A57')[i])+ln(f'M{156-114*b:.0f} {224+132*b:.0f} H{356+114*b:.0f}',W[0],6)
    s+=pa('M156 224 H214 L160 356 H42 Z',W[0],.3)+rr(38,350,436,24,7,W[0])+rr(38,350,436,10,5,W[2])
    for x,y,k in ((152,232,.7),(360,232,.7),(64,358,1),(448,358,1)): s+=g(rr(-15,-78,30,86,8,W[0])+rr(-3,-78,16,86,6,W[1])+el(0,-78,17,7,W[2]),x,y,k)
    return s+ln('M50 316 h28 M50 326 h28',"#EAD5A8",8)+ln('M74 322 Q120 372 150 338',"#EAD5A8",7)
C['river_dock']=dock()
C['kaaba']=O.X['kaaba_done']
def cloth():
    s=sh(190)
    for y,c,d,l in ((388,'#3FA39B','#2F857E','#6BC0B8'),(306,'#F2C75C','#D9A33F','#FBE39A'),(224,'#D8604F','#B2483A','#EC8A78')):
        s+=rr(84,y,344,82,30,c)+pa(f'M114 {y} H176 Q150 {y+41} 176 {y+82} H114 Q84 {y+82} 84 {y+52} V{y+30} Q84 {y} 114 {y} Z',d)+ln(f'M196 {y+24} H392',l,9)+ln(f'M214 {y+58} H404',d,7)
    s+=''.join(g(star8(0,0,13,'#FFF3DC'),x,265) for x in (330,374))
    s+=rr(236,214,34,262,8,'#8F5F36')+rr(236,214,13,262,6,'#6E4526')
    return s+pa('M252 218 C200 206 160 170 178 148 C200 126 244 170 252 214 C262 170 306 126 328 148 C346 170 306 206 252 218 Z','#A8713F')+pa('M252 212 C216 196 192 172 200 162 C212 152 242 182 252 212 C262 182 292 152 304 162 C312 172 288 196 252 212 Z','#7C5030')+el(252,214,24,18,'#B98250')
C['cloth_bundle']=cloth()
def light(): # a light spreading out, for his message: a star of light, rings going out from it
    s='<defs>'+rad('ml','#FFE9A0',1)+'</defs>'+glow('ml',256,256,256)
    s+=''.join(f'<circle cx="256" cy="256" r="{r}" fill="none" stroke="#FFFFFF" stroke-width="{w}" stroke-opacity="{o}"/>' for r,w,o in ((226,9,.55),(186,11,.75)))
    s+=''.join(g(pa(f'M-13 -118 L0 {-168 if i%2 else -196} L13 -118 Z','#F6C24A' if i%2 else '#F0A93B'),256,256,1,i*22.5) for i in range(16))
    return s+star8(256,256,112,'#F0A93B')+star8(256,256,98,'#FFD368')+ci(256,256,58,'#FFF3C4')+ci(256,256,40,'#FFFFFF')
C['message_light']=light()
def lamp1(k=1,c=('#C7774C','#A65C38','#E39A6E')): # a clay oil lamp with its flame, foot at 0,0
    s=pa('M-84 -66 Q-100 -20 -44 -10 L-34 0 H34 L44 -10 Q92 -20 104 -76 L74 -84 Q60 -66 0 -66 Z',c[0])+pa('M-84 -66 Q-100 -20 -44 -10 L-34 0 H-4 Q-44 -20 -40 -66 Z',c[1])+f'<path d="M-78 -58 q-44 -14 -30 14 q10 18 38 14" fill="none" stroke="{c[1]}" stroke-width="13" stroke-linecap="round"/>'
    s+=el(-8,-68,72,15,c[2])+el(-8,-68,44,8,'#6E3B22')+el(88,-80,17,8,'#6E3B22')
    return s+pa('M90 -84 C58 -112 78 -140 92 -172 C112 -142 122 -112 90 -84 Z','#F29A3B')+pa('M90 -86 C72 -104 84 -124 92 -146 C102 -124 110 -104 90 -86 Z','#FFE08A')
def lamps():
    s='<defs>'+rad('lg','#FFE9A0',.95)+'</defs>'+''.join(glow('lg',x,y,120) for x,y in ((192,150),(400,214),(214,330)))
    s+=sh(214)
    return s+rr(38,246,330,20,8,W[1])*0+g(lamp1(),256-80,252,.92)+g(lamp1(c=('#3FA39B','#2F857E','#74C6BE')),318,344,.98)+g(lamp1(c=('#D9A33F','#B98329','#F4CF73')),140,466,1.05)
def lamps(): # three lamps in a row, the middle one a little nearer
    s='<defs>'+rad('lg','#FFE9A0',.95)+'</defs>'+''.join(glow('lg',x,y,130) for x,y in ((150,246),(410,246),(286,196)))+sh(228)
    return s+g(lamp1(c=('#3FA39B','#2F857E','#74C6BE')),112,430,.86)+g(lamp1(c=('#D9A33F','#B98329','#F4CF73')),352,430,.86)+g(lamp1(),214,470,1.06)
C['three_lamps']=lamps()
def cavem(): # a plain cave mouth: rock and shade, nothing in it
    s=sh(246)+pa('M8 474 Q22 360 74 330 Q74 214 156 166 Q176 78 268 68 Q352 64 380 142 Q452 178 452 296 Q500 360 504 474 Z',ROCK[1])
    s+=pa('M8 474 Q22 360 74 330 Q74 214 156 166 L128 262 L160 318 L112 380 L140 474 Z',ROCK[0])+pa('M268 68 Q352 64 380 142 Q452 178 452 296 L410 250 L380 254 L352 168 L300 142 Z',ROCK[2])+pa('M452 296 Q500 360 504 474 H436 L420 390 Z',ROCK[2],.7)
    s+=pa('M144 474 Q132 290 206 236 Q262 200 320 238 Q388 292 376 474 Z',ROCK[0])+pa('M168 474 Q160 306 218 260 Q264 228 308 262 Q362 308 352 474 Z','#3B3238')+pa('M200 474 Q196 340 236 306 Q266 284 294 308 Q326 342 322 474 Z','#2B2429')
    s+=pa('M168 474 Q262 430 352 474 Z','#6B5F58')+ln('M212 128 l-22 40 M404 330 l-14 40 M92 398 l18 30',ROCK[0],9)
    return s+g(T.rock(110,ROCK),92,476)+g(T.rock(80,ROCK),428,478)+g(T.tuft(54),160,480)+g(T.tuft(46),388,480)
C['cave']=cavem()
def food(): # a cloth bundle of food tied with a torn strip of a belt
    s=sh(190)+shape('M256 214 C150 214 70 290 70 372 C70 440 130 472 256 472 C382 472 442 440 442 372 C442 290 362 214 256 214 Z','#F3E3C2',pa('M60 200 H236 Q130 300 176 480 H60 Z','#DCC497')+ln('M300 262 Q372 306 386 380','#FFF6E2',14)+ln('M236 262 Q206 320 214 396 M288 262 Q302 320 298 380','#DCC497',9))
    s+=pa('M240 204 C196 186 128 156 88 112 Q166 92 222 134 Q238 150 256 190 Q272 146 292 122 Q346 92 426 110 C384 158 318 186 274 204 Z','#F3E3C2')+pa('M240 204 C196 186 128 156 88 112 Q148 124 196 158 Q226 180 240 204 Z','#DCC497')+pa('M426 110 C384 158 318 186 274 204 Q300 164 340 128 Z','#E6D1A8')
    s+=pa('M302 214 Q372 222 420 266 L404 276 L414 292 L392 290 L390 308 Q350 262 292 240 Z','#C24F43')+pa('M296 224 Q330 262 342 322 L326 316 L318 334 L306 318 L294 326 Q300 276 272 236 Z','#D8604F')
    s+=rr(184,186,144,48,20,'#D8604F')+rr(184,186,50,48,20,'#B2483A')+ln('M206 210 H308','#F2C75C',8)
    return s
C['food_bundle']=food()
def brick(): return shape('M42 214 Q42 194 62 192 L388 178 Q400 178 410 186 L464 228 Q472 236 472 248 V346 Q472 362 456 364 L62 372 Q42 372 42 352 Z','#C99A62',pa('M42 192 L400 178 L474 236 L104 250 Z','#E3BE86')+pa('M30 190 L104 250 V380 H30 Z','#A67A46')+ln('M150 290 h44 M260 330 h60 M360 282 h40 M210 262 h20 M400 330 h30 M170 346 h26','#A67A46',8)+ln('M190 214 h50 M300 206 h34 M330 226 h44','#F3D9A8',7))
C['mud_brick']=brick()
def trunk(): # a palm trunk standing up: the drag piece, and the masjid's pillar
    s=sh(66)+shape('M208 26 H304 L322 470 H190 Z','#B07A4A',pa('M180 20 H238 L228 480 H180 Z','#8F5F36')+''.join(pa(f'M180 {y} Q256 {y+30} 332 {y} V{y+13} Q256 {y+43} 180 {y+13} Z','#8F5F36')+pa(f'M250 {y+38} l18 -16 l18 14 Z','#D3A06C') for y in range(46,470,58)))
    return s+el(256,28,48,14,'#E3BE86')+el(256,28,28,8,'#C99A62')+el(256,28,11,3.5,'#8F5F36')
C['palm_trunk']=trunk()
SIZE['masjid_trunk']=(124,656); C['masjid_trunk']='<g transform="scale(.75 1.42) translate(-173.3 -10.7)">'+trunk().replace(sh(66),'',1)+'</g>'
def kind(): # a heart over a little home
    return g(P.house(),256-256*.74,474-474*.74,.74)+heart(256,92,76,'#E9574A')+g(pa('M178 84 C150 116 176 170 214 192 C190 150 186 110 200 76 Z','#C8433A')+el(302,92,24,14,'#FFB3A6',28),256-256*.826,92-130*.826,.826)
C['kind_home']=kind()
# the five prayers: the sun's place in the sky over the same little hills
def pray(n,a,b,c,body,h1,h2,h3):
    B='M96 40 H416 Q472 40 472 96 V416 Q472 472 416 472 H96 Q40 472 40 416 V96 Q40 40 96 40 Z'
    s='<defs>'+lin('p'+n,[(0,a,1),(.62,b,1),(1,c,1)])+'</defs>'+pa(B,'#FFFFFF')
    I='M100 56 H412 Q456 56 456 100 V412 Q456 456 412 456 H100 Q56 456 56 412 V100 Q56 56 100 56 Z'
    C['prayer_'+n]=s+shape(I,'url(#p%s)'%n,body+pa('M40 380 Q130 300 236 352 T480 330 V480 H40 Z',h1)+pa('M40 420 Q170 356 300 400 T480 384 V480 H40 Z',h2)+pa('M40 446 Q220 412 480 438 V480 H40 Z',h3))
hal=lambda i,x,y,r,c,o=1:'<defs>'+rad(i,c,o)+'</defs>'+glow(i,x,y,r)
su=lambda x,y,r=52,c='#FFCB45',l='#FFE288':ci(x,y,r,c)+ci(x+6,y-6,r*.76,l)
pray('fajr','#5E6FB8','#C7A3CE','#FFD3AE',hal('h1',256,356,190,'#FFE6B0')+su(256,344,50,'#FFC46B','#FFDF9E')+spark(130,112,13,'#FFF8E0')+spark(372,96,10,'#FFF8E0')+ci(200,150,4,'#FFF8E0')+ci(318,158,4,'#FFF8E0'),'#8C7FB4','#76699F','#62578B')
pray('dhuhr','#4FB4EC','#9ED8F5','#DDF3FA',hal('h2',256,136,170,'#FFF3B8')+''.join(g(rr(-6,-102,12,28,6,'#FFD75E'),256,138,1,i*30) for i in range(12))+su(256,138,58)+land.cl(150,250,.55).replace('<!--S-->','').replace('<!--/S-->','')+land.cl(390,270,.42).replace('<!--S-->','').replace('<!--/S-->',''),'#A5D37D','#86C063','#6DAC4E')
pray('asr','#7CC3E8','#D3E9DC','#FFE9B4',hal('h3',366,220,180,'#FFEFB0')+su(366,222,54,'#FFBF45','#FFD97C')+land.cl(166,180,.6).replace('<!--S-->','').replace('<!--/S-->',''),'#C2CF7C','#A9BA62','#8FA24E')
pray('maghrib','#8A5AA8','#F0845E','#FFC46B',hal('h4',256,356,210,'#FFE08A')+su(256,352,62,'#F2603F','#FF8A5C')+pa('M80 214 q50 -22 110 0 z M290 176 q60 -22 120 0 z M300 262 q50 -16 96 0 z','#FFC9A0',.8),'#A6527A','#8A4170','#6F3462')
pray('isha','#141E4C','#2C3B7E','#5563A8',hal('h5',240,180,170,'#FFF3C4',.45)+crescent(236,184,72,'#F4D98A','#FFF3C4')+''.join(spark(x,y,r,'#FFF3D0') for x,y,r in ((356,120,16),(396,226,12),(126,130,11)))+''.join(ci(x,y,4,'#FFF3D0') for x,y in ((310,90),(330,252),(110,250),(160,96),(410,160))),'#2D3A70','#25305F','#1D274F')
# the cloak held flat by its four corners. Nothing lies on it.
SIZE['cloak']=(760,400)
def cloak():
    e='M20 34 Q40 14 74 34 Q220 74 380 66 Q540 74 686 34 Q720 14 740 34 Q750 60 722 84 Q684 200 722 316 Q750 340 740 366 Q720 386 686 366 Q540 326 380 334 Q220 326 74 366 Q40 386 20 366 Q10 340 38 316 Q76 200 38 84 Q10 60 20 34 Z'
    F=[f'M{a} {b} Q{c} {d} {x} {y}' for a,b,c,d,x,y in ((66,64,150,116,214,122),(60,72,110,140,132,172),(694,64,610,116,546,122),(700,72,650,140,628,172),(66,336,150,284,214,278),(60,328,110,260,132,228),(694,336,610,284,546,278),(700,328,650,260,628,228))]
    s=g(pa(e,'#000000',.13),0,12)+shape(e,'#B9764A',pa('M0 0 H250 Q170 200 250 400 H0 Z','#9A5D38')+''.join(pa(f'M{x} 0 Q{x+b} 200 {x} 400 H{x+w} Q{x+w+b} 200 {x+w} 0 Z',c) for x,w,b,c in ((126,26,30,'#F1DFBB'),(166,9,28,'#F1DFBB'),(608,26,-30,'#F1DFBB'),(585,9,-28,'#F1DFBB')))+''.join(ln(d,'#8A5030',8,.75) for d in F)+ln('M300 118 Q380 128 470 116 M320 282 Q400 270 450 284','#CF9468',9))
    return s
C['cloak']=cloak()
# the first masjid, 800 x 500: the parts the app puts together (the same places as the old drawing)
for n in ('ghost','walls','lit','roof','shade'): SIZE['masjid_'+n]=(800,500)
WX,WY,WW,WH=80,180,640,280
def m_arch(x,y,w,h,c,o=1): return pa(arch(x,y,w,h),c,o)
def walls():
    s=rr(WX,WY,WW,WH,0,'#CFA36B'); q=random.Random(4); r=WH/8
    for j in range(8):
        y=WY+WH-r*(j+1); n=8; w=WW/n
        for i in range(-1,n+1):
            x0=max(WX,WX+i*w+(w/2 if j%2 else 0)); x1=min(WX+WW,WX+(i+1)*w+(w/2 if j%2 else 0))
            if x1-x0<4: continue
            s+=rr(x0+1.5,y+1.5,x1-x0-3,r-3,5,q.choice(('#CFA36B','#D8AF78','#C6985F','#D3A870')))+rr(x0+5,y+4,x1-x0-10,5,2.5,'#E6C592',.8)
    s=rr(WX,WY,WW,WH,0,'#A67A46')+s.replace('#CFA36B"/>','#A67A46"/>',1)
    s+=pa(f'M{WX} {WY} H{WX+110} L{WX+70} {WY+WH} H{WX} Z','#7A5228',.18)
    # the door, and two windows still dark
    s+=m_arch(324,248,152,212,'#E6C592')+m_arch(340,266,120,194,'#7A4B2B')+clip('M340 460 V260 H400 V460 Z',m_arch(340,266,120,194,'#633A20'))+ln('M400 280 V460','#4E2D18',5)+ci(388,372,6,'#F2C75C')+ci(412,372,6,'#F2C75C')
    for x in (190,530): s+=m_arch(x-8,232,96,118,'#E6C592')+m_arch(x,242,80,108,'#5A3A24')+rr(x-12,346,104,14,5,'#E6C592')
    return s
C['masjid_walls']=walls()
C['masjid_lit']=''.join(hal(f'w{x}',x+40,300,96,'#FFE9A0',.8)+m_arch(x,242,80,108,'#FFD368')+m_arch(x+10,256,60,94,'#FFE9A0')+ln(f'M{x+20} 254 V350 M{x+40} 244 V350 M{x+60} 254 V350','#A8713F',5) for x in (190,530))
C['masjid_shade']=el(400,472,384,20,'#000000',0,.13)
def roof(ghost=False):
    s=''
    for k in range(8):
        x=106+k*84; s+=g(''.join(g(pa('M0 0 Q28 -46 86 -34 Q58 -14 0 0 Z',c),0,0,1.05,r) for r,c in ((-150,'#3F8449'),(-118,'#4F9A57'),(-84,'#6BB566'),(-50,'#4F9A57'),(-16,'#6BB566'),(14,'#3F8449'))),x,112)
    P_='M16 180 L76 98 H724 L784 180 Z'
    s+=shape(P_,'#D9B06C',pa('M0 80 H150 L70 190 H0 Z','#B98A48')+''.join(ln(f'M{x} 96 L{x+(x-400)*.12:.0f} 184','#B98A48',5) for x in range(90,730,32))+ln('M56 130 H744','#EBCB90',7))
    return s+rr(14,170,772,24,8,'#8F5F36')+rr(14,170,772,10,5,'#B07A4A')
C['masjid_roof']=roof()
gh=lambda d,o=.5:pa(d,'#FFFFFF',o)
C['masjid_ghost']=gh('M80 194 H720 V460 H476 V332 L400 248 L324 332 V460 H80 Z',.42).replace('L400 248 L324 332','C476 292 440 262 400 248 C360 262 324 292 324 332')+gh('M16 180 L76 98 H724 L784 180 V194 H16 Z',.55)+''.join(f'<path d="{d}" fill="none" stroke="#FFFFFF" stroke-width="5" stroke-dasharray="16 12" stroke-linecap="round" stroke-opacity=".95"/>' for d in ('M80 196 V460 H720 V196','M16 180 L76 98 H724 L784 180 V194 H16 Z',arch(340,266,120,194),arch(190,242,80,108),arch(530,242,80,108)))
if __name__=='__main__':
    import os; os.makedirs('sp',exist_ok=True); L=[]
    for n,s in C.items():
        w,h=SIZE.get(n,(512,512)); open(f'sp/{n}.svg','w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="{w}" height="{h}">{s}</svg>'); k=.75 if n not in SIZE else 1
        open(f'sp/{n}.html','w').write(f"<body style='margin:0;background:transparent'><img src='{n}.svg' style='display:block;width:{w*k:.0f}px'>"); L.append(f'sp/{n}.html,sp/{n}.png,{w*k:.0f},{h*k:.0f},t')
    open('sp/list','w').write('\n'.join(L)); print(len(L))
