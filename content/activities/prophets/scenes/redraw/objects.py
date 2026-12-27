from base import *
import things
from art0 import ART,N
spg=N['spg']; lan=N['lan']; AR=N['AR']; rings=N['rings']; T=N['T']; GOLDS=('#C48F2E','#E9B949','#F7D67C')
W=('#8F5F36','#B07A4A','#D3A06C'); C={}; X={}   # X: parts of the moving pieces
# ---- the ark
HULL='M6 240 Q60 292 256 296 Q452 292 506 240 Q506 380 428 450 H84 Q6 380 6 240 Z'
def seams(c,w=7,o=1): return ln('M22 318 Q100 348 256 350 Q412 348 490 318 M42 372 Q110 394 256 396 Q402 394 470 372',c,w,o)
def ark():
    s=rr(140,150,232,140,8,W[1])+rr(140,150,64,140,8,W[0])+''.join(ln(f'M144 {y} H368',W[0],4) for y in (186,222,258))
    s+=''.join(rr(x-27,186,54,58,10,W[0])+rr(x-19,194,38,42,6,'#FFD98A')+rr(x-19,194,14,42,6,'#F2B84E')+rr(x-3,194,6,42,1,W[0]) for x in (196,262,328))
    s+=pa('M108 160 L160 72 H352 L404 160 Q256 146 108 160 Z','#8A4A33')+pa('M160 72 H352 L404 160 Q330 150 256 150 L240 72 Z','#A85D40')+rr(148,58,216,22,11,'#C27A55')+rr(148,58,70,22,11,'#8A4A33')
    s+=shape(HULL,W[1],pa('M0 220 H150 Q120 360 190 460 H0 Z',W[0],.75)+seams(W[0])+''.join(ln(f'M{x} {y} v{h}',W[0],5) for x,y,h in ((170,300,42),(330,300,42),(250,354,38),(400,346,34),(120,346,30),(190,400,50),(320,400,50)))+ln('M300 322 H372 M290 372 H380',W[2],6,.8))
    return s+ln('M12 242 Q64 288 256 292 Q448 288 500 242',W[2],22)+ln('M12 242 Q40 268 110 281',W[0],22)
C['ark']=ark()
def ark_frame():
    s=shape(HULL,'#F1E2C2',pa('M0 220 H150 Q120 360 190 460 H0 Z','#E2CD9F',.8)+seams('#DCC592',6))
    s+=clip(HULL,''.join(ln(f'M{x} 268 Q{x+d} 380 {x+d*2.2} 460',c,20) for x,d,c in ((60,22,W[0]),(140,12,W[1]),(256,0,W[1]),(372,-12,W[1]),(452,-22,W[1]))))
    return s+ln('M12 242 Q64 288 256 292 Q448 288 500 242',W[1],24)+ln('M40 256 Q100 284 256 286 Q440 282 490 244',W[2],7)+rr(80,434,352,24,12,W[0])+rr(140,434,292,24,12,W[1])
C['ark_frame']=ark_frame()
C['wood_plank']=rr(8,192,496,128,18,W[0])+rr(8,192,496,104,18,W[1])+rr(20,200,472,20,10,W[2])+ln('M70 250 H210 M250 242 H300 M340 262 H450 M110 278 H180',W[0],7)+el(250,268,24,11,W[0])+el(250,268,12,5,W[1])+''.join(ci(x,246,11,'#6F7988')+ci(x+3,243,4,'#C6CDD6') for x in (40,472))
# ---- water
def bucket(level=True):
    B='M112 150 H400 L366 446 Q256 470 146 446 Z'
    s=f'<path d="M116 150 C120 10 392 10 396 150" fill="none" stroke="#6F7988" stroke-width="16" stroke-linecap="round"/>'
    s+=shape(B,W[1],pa('M100 140 H180 L206 470 H100 Z',W[0],.8)+''.join(ln(f'M{a} 150 L{b} 460',W[0],6) for a,b in ((196,214),(256,256),(316,298),(360,334)))+pa('M100 214 Q256 238 410 214 V246 Q256 272 100 246 Z','#8D97A6')+pa('M100 214 Q160 224 200 227 V259 Q150 254 100 246 Z','#6F7988')+pa('M120 370 Q256 394 400 370 V400 Q256 426 120 400 Z','#8D97A6')+pa('M120 370 Q170 380 208 384 V415 Q160 410 120 400 Z','#6F7988'))
    return s+el(256,150,146,42,W[2])+el(256,152,126,32,'#3F8FD0')+el(262,156,112,24,'#6DB9EC')+ln('M200 150 h56 M290 162 h40','#E4F5FD',7)+ci(116,150,13,'#6F7988')+ci(396,150,13,'#6F7988')
C['water_bucket']=bucket()
C['spring']=spg
def cup(water=1):
    B='M92 128 H364 L330 440 Q228 462 126 440 Z'
    s=f'<path d="M352 196 C470 178 470 364 338 366" fill="none" stroke="#A3653A" stroke-width="34" stroke-linecap="round"/><path d="M356 192 C452 184 448 350 340 354" fill="none" stroke="#C98553" stroke-width="14" stroke-linecap="round"/>'
    s+=shape(B,'#C98553',pa('M80 120 H168 L190 460 H80 Z','#A3653A',.8)+pa('M80 236 Q228 262 380 236 V300 Q228 328 80 300 Z','#F4E3C4')+pa('M80 236 Q130 246 176 250 L180 314 Q130 310 80 300 Z','#DCC49A')+''.join(pa(f'M{x} {y} l18 20 l-18 20 l-18 -20 Z','#2F9E96') for x,y in ((140,252),(198,258),(256,258),(314,252)))+ln('M296 330 L282 420','#E3AA7C',12))
    s+=el(228,128,138,36,'#E3AA7C')+el(228,130,118,27,'#7A4526')
    return s+(el(228,132,112,23,'#3F8FD0')+el(234,136,98,16,'#6DB9EC')+ln('M184 132 h48','#E4F5FD',7) if water else '')
C['clay_cup']=cup()
def trough(): return clip('M0 0 H512 V512 H0 Z',use('quran-zoo/zoo_trough',256,256))
X['trough']=use('quran-zoo/zoo_trough',256,256)
# ---- the storehouse: its door stands where the app's grain rises (0.34 to 0.66 across, 0.48 to 0.92 down)
DOOR='M174 471 V330 Q174 246 256 246 Q338 246 338 330 V471 Z'
def store(open_=True):
    s=el(256,474,236,16,'#000000',0,.13)+''.join(ln(f'M{x} 128 V96',W[0],12) for x in (196,316))
    s+=shape('M96 200 C96 92 176 48 256 48 C336 48 416 92 416 200 Z','#E3BE86',pa('M80 220 C90 80 190 40 236 44 C176 90 160 140 164 220 Z','#C99E63',.85)+ln('M250 74 Q330 82 364 150','#F3DCB2',12))+ci(256,46,14,'#C48F2E')+ci(260,42,7,'#F7D67C')
    s+=shape('M44 190 H468 V474 H44 Z','#D9AE72',pa('M44 190 H128 V474 H44 Z','#BC8D50',.8)+''.join(rr(x,y,46,12,5,'#C99B5E') for x,y in ((144,262),(380,300),(360,420),(96,400),(60,330),(420,250))))
    s+=rr(24,178,464,34,12,'#EFD09E')+rr(24,178,110,34,12,'#C99E63')+''.join(star8(x,195,9,'#B4633A') for x in (170,227,284,341,398))
    s+=''.join(pa(arch(x-26,266,52,74),'#8F5F36')+pa(arch(x-17,277,34,54),'#5E3D22')+ln(f'M{x} 278 V330 M{x-16} 306 H{x+16}','#8F5F36',5) for x in (104,408))
    s+=pa('M156 474 V330 Q156 228 256 228 Q356 228 356 330 V474 Z','#8F5F36')+pa(DOOR,'#4E3119')
    return s
def grain(level=1): # level: how high the grain stands in the doorway
    y=471-164*level
    return clip(DOOR,pa(f'M160 480 V{f(y+26)} Q200 {f(y-6)} 256 {f(y-10)} Q316 {f(y-6)} 352 {f(y+26)} V480 Z','#E2A93B')+pa(f'M160 480 V{f(y+26)} Q180 {f(y+8)} 206 {f(y)} Q196 {f(y+70)} 210 480 Z','#C48F2E')+pa(f'M216 {f(y+10)} Q256 {f(y-4)} 306 {f(y+12)} Q258 {f(y+8)} 216 {f(y+10)} Z','#F7D67C')+''.join(el(172+(i*47)%170,y+34+(i*29)%150,7,4,('#F7D67C','#C48F2E')[i%2],(i*40)%90) for i in range(22)))
X['storehouse_open']=store(); X['grain']=grain()
C['storehouse']=store()+grain(.34)
def wheat(x,y,h,rot=0,c=('#C48F2E','#F2C75C')): return g(ln(f'M0 0 V{-h}',c[0],h*.05)+''.join(leafp(h*.24,h*.075,c[i%2],(-32 if i%2 else 32),0,-h*(.42+.09*i)) for i in range(6))+leafp(h*.26,h*.07,c[1],0,0,-h*.92),x,y,1,rot)
def sack():
    B='M186 152 C96 200 60 300 84 390 C96 440 150 456 256 456 C362 456 416 440 428 390 C452 300 416 200 326 152 Z'
    s=el(256,458,184,16,'#000000',0,.13)+pa('M176 150 C150 116 150 84 134 56 Q176 74 206 52 Q230 76 256 50 Q286 78 310 54 Q340 74 380 58 C360 88 360 118 336 150 Z','#E9CB94')+pa('M176 150 C150 116 150 84 134 56 Q160 68 184 62 C186 96 200 124 222 150 Z','#C9A062')+''.join(ci(x,y,13,c) for x,y,c in ((206,74,'#E2A93B'),(236,66,'#F2C75C'),(268,72,'#E2A93B'),(298,66,'#F2C75C'),(322,76,'#E2A93B')))+pa('M150 60 Q176 80 206 66 Q232 90 256 66 Q286 92 310 68 Q340 88 372 66 Q362 100 344 122 H172 Q160 90 150 60 Z','#E9CB94')
    s+=shape(B,'#DDB67C',pa('M60 140 H190 Q110 320 200 470 H60 Z','#BC9058',.8)+ln('M206 188 Q190 220 186 250 M306 188 Q322 216 328 246 M256 184 V214','#BC9058',8)+ln('M372 230 Q402 300 390 370','#F0D3A3',14))
    return s+rr(170,136,172,30,15,'#A8453B')+rr(170,136,56,30,15,'#87342D')+ln('M330 154 q34 16 28 52 M330 154 q50 -2 58 26','#A8453B',11)+wheat(256,418,196)+wheat(230,420,150,-26)+wheat(282,420,150,26)
C['grain_sack']=sack()
# ---- the Kaaba going up
KW=410
def kface(fill_l,fill_r,top): return g(pa(f'M{-KW*.5} {-KW*.86} L0 {-KW*.98} L{KW*.5} {-KW*.86} L0 {-KW*.74} Z',top)+pa(f'M{-KW*.5} {-KW*.86} L0 {-KW*.74} V{KW*.04} L{-KW*.5} {-KW*.1} Z',fill_l)+pa(f'M{KW*.5} {-KW*.86} L0 {-KW*.74} V{KW*.04} L{KW*.5} {-KW*.1} Z',fill_r),256,446)
floor=pa('M256 350 L496 404 L256 478 L16 404 Z','#F3EDE0')+pa('M16 404 L256 478 L496 404 V416 L256 492 L16 416 Z','#D3C8B4')
def kwall(rows=8,of=8): # stone, laid a row at a time
    s=''; H=KW*.76/of; TL=lambda k:(-KW*.1-H*k, KW*.04-(KW*.78/of)*k) # y at the outer edge, at the middle edge
    h2=KW*.78/of
    if rows==0: return s
    yo,ym=TL(rows)
    s+=pa(f'M{-KW*.5} {f(yo)} L0 {f(yo-KW*.12)} L{KW*.5} {f(yo)} L0 {f(ym)} Z','#C9BFAE' if rows==of else '#6F6A62')
    if rows<of: s+=pa(f'M{-KW*.44} {f(yo)} L0 {f(yo-KW*.1)} L{KW*.44} {f(yo)} L0 {f(ym-KW*.02)} Z','#57524B')
    for k in range(rows):
        a,b=TL(k); c,d=TL(k+1)
        s+=pa(f'M{-KW*.5} {f(a)} V{f(c)} L0 {f(d)} V{f(b)} Z',('#8B857B','#968F84')[k%2])+pa(f'M{KW*.5} {f(a)} V{f(c)} L0 {f(d)} V{f(b)} Z',('#B3AB9E','#BEB6A8')[k%2])
        s+=ln(f'M{-KW*.5} {f(c)} L0 {f(d)}','#A79F93',5)+ln(f'M{KW*.5} {f(c)} L0 {f(d)}','#D6CFC2',5)
        for u in ((.18,.5,.82) if k%2 else (.34,.66)):
            s+=ln(f'M{f(-KW*.5*u)} {f(b+(a-b)*u-3)} V{f(d+(c-d)*u+5)}','#756F66',4)+ln(f'M{f(KW*.5*u)} {f(b+(a-b)*u-3)} V{f(d+(c-d)*u+5)}','#978F83',4)
    return s
from gates import kaaba
def kghost(n=0): 
    if n:
        y=-KW*.1-KW*.095*n; m=KW*.04-KW*.0975*n
        return pa(f'M{-KW*.5} {-KW*.86} L0 {-KW*.98} L{KW*.5} {-KW*.86} V{f(y)} H{-KW*.5} Z','#FFFFFF',.5)+f'<path d="M{-KW*.5} {f(y-8)} V{-KW*.86} L0 {-KW*.98} L{KW*.5} {-KW*.86} V{f(y-8)} M{-KW*.5} {-KW*.86} L0 {-KW*.74} L{KW*.5} {-KW*.86} M0 {-KW*.74} V{f(m-14)}" fill="none" stroke="#B9AE9A" stroke-width="7" stroke-dasharray="20 14" stroke-linejoin="round" stroke-linecap="round"/>'
    d=f'M{-KW*.5} {-KW*.86} L0 {-KW*.98} L{KW*.5} {-KW*.86} V{-KW*.1} L0 {KW*.04} L{-KW*.5} {-KW*.1} Z M{-KW*.5} {-KW*.86} L0 {-KW*.74} L{KW*.5} {-KW*.86} M0 {-KW*.74} V{KW*.04}'
    return pa(f'M{-KW*.5} {-KW*.86} L0 {-KW*.98} L{KW*.5} {-KW*.86} V{-KW*.1} L0 {KW*.04} L{-KW*.5} {-KW*.1} Z','#FFFFFF',.5)+f'<path d="{d}" fill="none" stroke="#B9AE9A" stroke-width="7" stroke-dasharray="20 14" stroke-linejoin="round" stroke-linecap="round"/>'
def kstage(n): return floor+g((kghost(n) if n<8 else '')+kwall(n),256,446)
C['kaaba_frame']=kstage(0); X['kaaba_wall_4']=kstage(4); X['kaaba_wall_8']=kstage(8); X['kaaba_done']=floor+g(kaaba(KW),256,446)
C['kaaba_stone']=shape('M34 176 Q34 150 62 148 H450 Q478 150 478 178 V340 Q476 368 448 368 H64 Q34 368 34 338 Z','#A9A193',pa('M20 300 H500 V380 H20 Z','#8B857B')+pa('M20 140 H110 L90 380 H20 Z','#8B857B',.8)+pa('M50 148 H470 L452 198 H96 Z','#CFC8BA')+el(200,256,26,12,'#8B857B')+el(350,238,18,9,'#8B857B')+el(300,278,12,7,'#8B857B')+ln('M392 270 l26 -14 M150 226 l22 8','#8B857B',7))
# ---- Shu'ayb's scales
def stand(): return el(256,470,150,14,'#000000',0,.13)+pa('M146 466 Q152 424 256 420 Q360 424 366 466 Z',W[0])+pa('M256 420 Q360 424 366 466 H244 Z',W[1])+rr(238,110,36,322,12,W[0])+rr(254,110,20,322,9,W[1])+rr(226,396,60,24,10,GOLDS[0])+rr(244,396,42,24,10,GOLDS[1])
def beam(): return ln('M104 116 Q180 96 256 104 Q332 96 408 116',W[0],30)+ln('M114 110 Q184 94 256 98 Q328 94 394 108',W[2],9)+ci(104,116,16,GOLDS[1])+ci(408,116,16,GOLDS[1])
hub=ci(256,104,36,GOLDS[0])+ci(260,99,26,GOLDS[2])+ci(256,103,11,GOLDS[0])
def span(goods=0,n=0): # a pan on its cords, its hook at 0,0
    s=ln('M0 0 L-74 176 M0 0 L74 176','#8F5F36',7)
    if goods: s+=''.join(ci(a,b,24,c)+ci(a+7,b-8,8,'#FFFFFF',.45) for a,b,c in ((-46,158,'#D9762E'),(0,154,'#F29A4A'),(46,158,'#D9762E'),(-24,124,'#F29A4A'),(24,124,'#D9762E'),(0,96,'#F29A4A')))
    for i in range(n): s+=g(weight(),(i-(n-1)/2)*44-256*.2,176-462*.2,.2)
    return s+pa('M-92 172 H92 Q78 236 0 236 Q-78 236 -92 172 Z',GOLDS[1])+pa('M-92 172 H-40 Q-36 218 0 236 Q-78 236 -92 172 Z',GOLDS[0])+rr(-98,162,196,20,10,GOLDS[2])
def weight(hollow=False):
    c,d,l=('#6F7988','#4F5866','#A9B2BE') if not hollow else ('#B4BCC8','#8D97A6','#E3E8EF')
    B='M176 190 H336 L396 424 Q400 456 366 458 H146 Q112 456 116 424 Z'
    s=el(256,460,160,13,'#000000',0,.12)+f'<circle cx="256" cy="92" r="46" fill="none" stroke="{d}" stroke-width="28"/><path d="M256 46 A46 46 0 0 1 302 92" fill="none" stroke="{l}" stroke-width="12" stroke-linecap="round"/>'+rr(212,128,88,76,16,d)+rr(244,128,56,76,16,c)
    s+=shape(B,c,pa('M100 180 H222 L190 470 H100 Z',d,.85)+pa('M300 190 H336 L382 380 L346 400 Z',l,.8))
    if hollow: s+=pa('M206 262 L246 246 L262 268 L300 252 L322 300 L306 330 L330 372 L282 396 L262 380 L224 402 L196 356 L212 318 Z','#3A4250')+pa('M206 262 L246 246 L262 268 L300 252 L322 300 L300 282 L264 292 L240 272 L218 290 Z','#262C37')+ln('M330 372 l24 30 M196 356 l-26 22 M322 300 l28 -14',d,7)
    else: s+=rr(196,300,130,74,16,d,.75)+star8(261,337,24,l)
    return s
C['scale_weight']=weight(); C['scale_weight_hollow']=weight(True)
def scales(tilt=0,goods=1,n=0):
    a=math.radians(tilt); Lx,Ly=256-152*math.cos(a),104+152*math.sin(a)+12*math.cos(a); Rx,Ry=256+152*math.cos(a),104-152*math.sin(a)+12*math.cos(a)
    return stand()+g(span(goods),Lx,Ly)+g(span(0,n),Rx,Ry)+g(g(beam(),-256,-104),256,104,1,-tilt)+hub
C['balance_scale']=scales(0,0)
for i,(t,n) in enumerate(((15,0),(7,2),(0,3))): X[f'scales_{i}']=scales(t,1,n)
X['scales_stand']=stand()+hub; X['scales_beam']=beam(); X['scales_pan']=g(span(),256,60); X['scales_pan_goods']=g(span(1),256,60)
# ---- Dawud's armour
AK=lambda s:g(s,256-256*1.16,256-272*1.16,1.16)
C['armour_frame']=AK(shape(AR,'#E4E9F0',''.join(f'<circle cx="{70+i*26+(13 if j%2 else 0)}" cy="{124+j*21}" r="11" fill="none" stroke="#D0D8E2" stroke-width="4"/>' for j in range(14) for i in range(15)))+f'<path d="{AR}" fill="none" stroke="#8D97A6" stroke-width="8" stroke-dasharray="20 13" stroke-linejoin="round" stroke-linecap="round"/>')
ARM=ART['armour']; X['armour_done']=AK(ARM[ARM.index('<path'):] if '<path' in ARM else ARM)
def ring(r=196,w=62): 
    o=lambda r,c,w,e='':f'<circle cx="256" cy="256" r="{r}" fill="none" stroke="{c}" stroke-width="{w}"{e}/>'
    return o(r,'#5F6979',w)+o(r+4,'#8D97A6',w*.62)+f'<path d="M256 {256-r-6} A{r+6} {r+6} 0 0 1 {256+r+6} 256" fill="none" stroke="#DDE3EB" stroke-width="13" stroke-linecap="round"/><path d="M{256-r+4} 268 A{r-4} {r-4} 0 0 0 214 {256+r-14}" fill="none" stroke="#4A5260" stroke-width="10" stroke-linecap="round"/>'
C['iron_ring']=ring()
# ---- sky badges
def badge(s,sky,lite): 
    ID='M256 8 a248 248 0 1 0 .1 0 Z'; IN='M256 28 a228 228 0 1 0 .1 0 Z'
    return pa(ID,'#FFFFFF')+clip(IN,pa(IN,sky)+ci(256,256,170,lite)+s)
NI=('#2B3A67','#384A82')
def st5(x,y,r,rot=0): return g(fstar(r,'#E9B949','#FBE39A'),x,y,1,rot)
def rays(): return ''.join(g(pa('M-24 -134 Q0 -206 24 -134 Z','#F6A93B' if i%2 else '#FFC94D'),256,256,1,i*30) for i in range(12))
C['sun']=badge(''.join(ci(256,256,r,'#FFF1B8',o) for r,o in ((206,.3),(160,.4)))+rays()+ci(256,256,118,'#F2A233')+ci(256,256,106,'#FFC94D')+ci(276,236,74,'#FFDD80'),'#8CC8EC','#A9D8F3')
C['moon']=badge(''.join(ci(246,256,r,'#FFF3C4',o) for r,o in ((190,.1),(156,.12)))+crescent(240,260,142,'#F2D581','#FFF3C4')+''.join(st5(x,y,r) for x,y,r in ((352,158,24),(398,270,15),(120,130,12)))+spark(330,356,12)+spark(150,400,9),*NI)
C['sky_star']=badge(''.join(ci(256,258,r,'#FFD66B',o) for r,o in ((184,.14),(144,.18)))+st5(256,262,104)+st5(116,166,17)+st5(398,370,18)+spark(394,146,14)+spark(120,360,11)+spark(330,96,8),*NI)
E=[(256,92,30),(168,112,26),(346,112,26),(98,186,26),(414,186,26),(82,284,28),(430,284,28),(128,372,26),(384,372,26),(206,420,26),(306,420,26)]
C['eleven_stars']=badge(''.join(st5(x,y,r,(i*17)%20-10) for i,(x,y,r) in enumerate(E))+''.join(spark(x,y,r,'#FFFFFF',.8) for x,y,r in ((200,220,8),(320,330,9),(300,190,6),(190,320,6))),*NI); assert len(E)==11
C['star_piece']=g(fstar(212,'#E9B949','#FBE39A'),256,272)+el(196,176,26,14,'#FFFFFF',-34,.8)
# ---- leaf for a name: calm in the middle, white letters go on it
LF='M10 262 C70 120 210 76 330 96 C420 112 478 176 504 246 C452 372 330 436 206 420 C110 408 44 344 10 262 Z'
C['leaf_name']=shape(LF,'#3F9150',pa('M0 262 Q250 300 512 246 V460 H0 Z','#36804A')+ln('M60 214 Q150 128 290 124','#6DB96F',14)+''.join(ln(q,'#337A46',6) for q in ('M120 268 Q150 200 196 152','M330 262 Q356 200 390 160','M140 284 Q170 340 214 388','M330 276 Q352 324 380 360')))+ln('M8 262 L36 262','#2E6E3F',14)
def lantern():
    return g(lan(),256-256*1.34,-104,1.34)
C['lantern']=lantern(); C['lantern_marker']=C['lantern']
# ---- the basket on the river: covered, and never with anybody in it to see
def basket():
    B='M44 262 H468 Q456 420 366 446 H146 Q56 420 44 262 Z'
    s=pa('M70 262 Q96 120 256 112 Q416 120 442 262 Z','#EAF3FB')+pa('M70 262 Q96 120 256 112 Q170 150 170 262 Z','#C9DCEE')+''.join(star8(x,y,15,'#7FB0EA') for x,y in ((214,200),(290,168),(352,216),(286,236)))+pa('M70 240 Q160 214 256 238 Q350 212 442 240 V286 H70 Z','#FFFFFF')
    s+=shape(B,'#C99A5A',pa('M30 250 H140 Q130 400 210 460 H30 Z','#A8763C',.8)+''.join(ln(f'M{x+(20 if j%2 else 0)} {y} h26',('#8A5E2C','#E3BE86')[(i+j)%2],15) for j,y in enumerate((304,336,368,400,430)) for i,x in enumerate(range(50,470,44))))
    return s+ln('M52 268 H460','#8A5E2C',34)+ln('M54 264 H458','#C99A5A',22)+''.join(ln(f'M{x} 272 l18 -16','#F0D3A3',8) for x in range(66,450,34))
C['basket_marker']=basket()
C['staff']=g(ART['staff'],256-250*1.18,256-262*1.18,1.18)
C['cradle']=g(ART['cradle'],256-256*1.24,256-292*1.24,1.24)
C['quran_stand']=g(ART['quran'],256-256*1.14,256-272*1.14,1.14)
def banner():
    s=el(130,472,70,12,'#000000',0,.13)+rr(102,40,26,436,11,W[0])+rr(114,40,14,436,7,W[2])+ci(115,34,24,GOLDS[1])+ci(119,29,10,GOLDS[2])
    F='M128 76 C210 40 270 122 356 90 C410 72 440 74 482 94 L430 176 L482 262 C430 236 400 246 356 262 C270 292 210 216 128 252 Z'
    return s+shape(F,'#3FA06A',pa('M120 60 H190 Q176 160 196 260 H120 Z','#2E7D51')+pa('M240 70 Q290 100 330 96 Q316 180 332 280 Q280 270 236 244 Q256 160 240 70 Z','#5BB882',.8)+ln('M128 96 C210 60 270 142 356 110 C410 92 430 94 470 104 M128 232 C210 196 270 272 356 242 C400 226 430 220 470 246','#F2C75C',9))+star8(296,176,30,'#F2C75C')
C['tribe_banner']=banner()
