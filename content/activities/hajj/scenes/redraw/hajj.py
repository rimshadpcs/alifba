# The Hajj journey's 14 scenes and Umrah's 5 at night, 1920 x 1080. Backdrops only: whatever the app draws or reveals
# (signs, wells, pillars, tents to pitch, baskets, figures, stars to light) is left out and its place kept clear.
from kit import *
from things import *
from gates import kaaba,spark,lin,rad,glow
from signs import cl,moonp
import re,sys
W,H,HZ=1920,1080,540
SKY=dict(day=('#D6ECF8','#B9E0F5','#EEF7F4','#FFF6E2'),dawn=('#FBE0CC','#FBD0BE','#FDE7CF','#FFF4DC'),sunset=('#F6C49A','#F4AE86','#FAD0A0','#FFE9BE'),night=('#2B3A67','#263461','#3B4C86','#5A66A2'))
TINT=dict(day=('#FFFFFF',0),dawn=('#F2A27E',.16),sunset=('#EE8A50',.2),night=('#26336A',.56))
def mix(a,b,t): A=[int(a[i:i+2],16) for i in(1,3,5)]; B=[int(b[i:i+2],16) for i in(1,3,5)]; return '#'+''.join(f'{round(p+(q-p)*t):02X}' for p,q in zip(A,B))
def lit(s,t): c,k=TINT[t]; return s if not k else re.sub(r'#[0-9A-Fa-f]{6}\b',lambda m:mix(m[0],c,k),s) # the land in the light of its time of day
GN=dict(marble=('#8489C2',.5),sand=('#50528A',.42),stony=('#38447E',.72)) # moonlight on the ground
def ground(s,t,kind='sand'):
    if t!='night': return lit(s,t)
    c,k=GN[kind]; return re.sub(r'#[0-9A-Fa-f]{6}\b',lambda m:mix(m[0],c,k),s)
def curve(y,parts,c,o=1): return pa(f'M-10 {H+10} L'+' L'.join(f'{x} {f(y-sum(a*math.sin(2*math.pi*n*x/W+p) for a,n,p in parts))}' for x in range(-10,W+21,15))+f' L{W+10} {H+10} Z',c,o)
def sky(t,sun=None,clouds=((560,170,.62),(1250,120,.5)),moon=(1600,170),clear=(),mk=.5):
    a,b,c,d=SKY[t]; s='<defs>'+lin('sky',[(0,a,1),(.1,a,1),(.42,b,1),(.8,c,1),(1,d,1)])+rad('hz',d,.95,.5)+rad('sn','#FFF1BE',.95,.4)+'</defs>'+f'<rect width="{W}" height="600" fill="url(#sky)"/>'
    if t=='night':
        q=random.Random(8); s+=f'<ellipse cx="960" cy="560" rx="1200" ry="230" fill="url(#hz)" opacity=".55"/>'
        for i in range(74):
            x,y=q.uniform(50,W-50),q.uniform(30,430)
            if ((x<230 or x>W-270) and y<230) or math.hypot(x-moon[0],y-moon[1])<120 or any(math.hypot(x-p*W,y-r*H)<110 for p,r in clear): continue
            s+=ci(x,y,q.uniform(1.6,3.2),'#E8EDFF',.8) if i%5 or clear else spark(x,y,q.uniform(7,11),'#FFF1C9',.95)
        return s+glow('sn',*moon,240*mk,.4)+g(moonp(),*moon,mk)
    if sun: x,y=sun; s+=glow('sn',x,y,230)+ci(x,y,72,'#FFE9A6',.8)+ci(x,y,56,'#F6C445')+ci(x+4,y-4,48,'#FFD666')
    s+=f'<ellipse cx="960" cy="560" rx="1300" ry="200" fill="url(#hz)" opacity=".8"/>'
    col=('#FFFFFF','#DCEAF4','#F4F9FC') if t=='day' else ('#FFF6EC','#F3CDB8','#FFEBDD')
    return s+''.join(g(cl(*col),x,y,k) for x,y,k in clouds)
# ---- land ----
def far(seed=1,y=470): # two soft ranges, paler the farther
    q=random.Random(seed); s=''
    for yy,amp,step,c,l in ((y-34,56,150,'#C6CFDA','#D6DDE5'),(y+16,42,190,'#B9B8BC','#CBC9CA')):
        x=-60; P=[]
        while x<W+step: P.append((x,yy+q.uniform(0,amp*.5))); P.append((x+step*.5,yy-q.uniform(amp*.05,amp*1.25))); x+=step
        s+=soft(f'M-60 {HZ+40} L'+' L'.join(f'{f(x)} {f(v)}' for x,v in P)+f' L{W+80} {HZ+40} Z',c,16)
        for i in range(1,len(P)-1,2): (x0,y0),(x1,y1)=P[i],P[i+1]; s+=pa(f'M{f(x0)} {f(y0-6)} L{f(x1)} {f(y1)} L{f(x1-step*.16)} {HZ+30} L{f(x0+step*.12)} {f(y0+60)} Z',l,.8)
    return s
def soft(d,c,w): return f'<path d="{d}" fill="{c}" stroke="{c}" stroke-width="{w}" stroke-linejoin="round"/>'
def mount(x0,x1,px,py,base=HZ+14,seed=3): # a near granite mountain: a dark face, a sunlit face, ledges and boulders
    q=random.Random(seed); h=base-py; D,M,L,LL='#7F6B5C','#9A8371','#BDA48C','#D3BCA2'; n=6
    Lf=[(x0+(px-x0)*i/n+q.uniform(-12,12),base-h*(i/n)**1.2-q.uniform(-.03,.07)*h) for i in range(1,n)]; Rt=[(px+(x1-px)*i/n+q.uniform(-12,12),base-h*(1-i/n)**1.2-q.uniform(-.03,.07)*h) for i in range(1,n)]
    P=[(x0,base)]+Lf+[(px,py)]+Rt+[(x1,base)]; d='M'+' L'.join(f'{f(x)} {f(y)}' for x,y in P)+' Z'
    Z=[(px,py-20)]; k=5
    for i in range(1,k+1): Z.append((px-h*.1*i/k+(h*.13 if i%2 else -h*.05),py+h*i/k+10))
    Z[0]=(px,py); lit_=soft('M'+' L'.join(f'{f(x)} {f(y)}' for x,y in [(px,py)]+Rt+[(x1,base)]+Z[:0:-1])+' Z',L,12); b=''
    for i in range(int((x1-px)/62)): # sunlit slabs, and shaded folds, on the bright side
        t=q.uniform(.12,.85); x=px+(x1-px)*t; top=base-h*(1-t)**1.2; y=q.uniform(top+h*.1,base-h*.08) if base-h*.08>top+h*.1 else base; w=q.uniform(.1,.2)*h
        b+=pa(f'M{f(x)} {f(y)} L{f(x+w*.7)} {f(y-w*.22)} L{f(x+w*1.2)} {f(y+w*.3)} L{f(x+w*.45)} {f(y+w*.5)} Z',LL if i%3 else M,.9)
    for i in range(int((px-x0)/74)):
        t=q.uniform(.15,.85); x=x0+(px-x0)*t; top=base-h*t**1.2; y=q.uniform(top+h*.12,base-h*.08) if base-h*.08>top+h*.12 else base; w=q.uniform(.1,.2)*h
        b+=pa(f'M{f(x)} {f(y)} L{f(x+w*.8)} {f(y-w*.26)} L{f(x+w)} {f(y+w*.26)} L{f(x+w*.3)} {f(y+w*.42)} Z',M,.95)
    return soft(d,D,12)+lit_+clip(d,b)
def sand(seed=2,stones=True): # sand from the horizon down: soft dunes, a few pebbles, quiet where the words sit
    q=random.Random(seed); s=rr(-10,HZ,W+20,H-HZ+20,0,'#F1DDAE')+curve(HZ+22,((7,2,seed),(4,5,1)),'#E7CB94')+curve(HZ+66,((12,2,seed+1.4),(5,5,.4)),'#F0D9A6')+curve(HZ+150,((16,1.5,seed+.6),(5,4,2)),'#F6E4B8')+curve(HZ+168,((16,1.5,seed+.6),(5,4,2)),'#F3DFB0')+curve(HZ+300,((14,2,seed+2),(4,5,0)),'#F8EBCB')
    for i in range(16): x=q.uniform(60,W-60); y=q.uniform(HZ+70,HZ+330); s+=ln(f'M{f(x)} {f(y)} q{f(q.uniform(30,60))} -8 {f(q.uniform(80,140))} 0','#E3C68C',4,.45)
    if stones:
        for i in range(13): x=(q.uniform(0,.26) if i%2 else q.uniform(.74,1))*W; y=q.uniform(HZ+90,HZ+430); r=q.uniform(8,17); s+=el(x-4,y+r*.35,r*1.3,r*.4,'#D9BC82',0,.7)+el(x,y,r,r*.62,'#B7A18A')+el(x+r*.2,y-r*.16,r*.66,r*.36,'#D2BFA8')
    return s
def tent(x,y,w): # a white Mina tent with its pointed roof
    return pa(f'M{f(x-w*.4)} {f(y-w*.34)} H{f(x+w*.4)} V{f(y)} H{f(x-w*.4)} Z','#FFFFFF')+pa(f'M{f(x-w*.4)} {f(y-w*.34)} H{f(x-w*.12)} V{f(y)} H{f(x-w*.4)} Z','#DDE3EA')+pa(f'M{f(x-w*.5)} {f(y-w*.32)} Q{f(x-w*.12)} {f(y-w*.46)} {f(x)} {f(y-w*.86)} Q{f(x+w*.12)} {f(y-w*.46)} {f(x+w*.5)} {f(y-w*.32)} Z','#FFFFFF')+pa(f'M{f(x-w*.5)} {f(y-w*.32)} Q{f(x-w*.12)} {f(y-w*.46)} {f(x)} {f(y-w*.86)} Q{f(x-w*.06)} {f(y-w*.5)} {f(x-w*.14)} {f(y-w*.32)} Z','#CDD6DF')+pa(f'M{f(x-w*.03)} {f(y)} V{f(y-w*.18)} Q{f(x+w*.08)} {f(y-w*.3)} {f(x+w*.19)} {f(y-w*.18)} V{f(y)} Z','#8E9BAE')
def camp(x0,x1,y,w,rows=1,rise=0): # rows of tents, the farther ones first; rise: how much the slope climbs to the right
    s=''
    for r in range(rows-1,-1,-1):
        x=x0+(w*.5 if r%2 else 0); u=w*(1-.1*r)
        while x<x1: s+=tent(x,y-r*w*.5-(x-x0)*rise,u); x+=w*1.04
    return s
def neem(x,y,h,c='green'): return el(x-h*.1,y+3,h*.42,h*.055,'#D9BC82',0,.75)+g(tree(h,c),x,y)
def date(x,y,h,k=None): return el(x-h*.08,y+3,h*.26,h*.04,'#D9BC82',0,.75)+g(palm(h*.74,k or h/170),x,y)
def scrub(x,y,u): return g(tuft(u,'#A9B871','#8A9A55'),x,y)
# ---- the Haram ----
S1,S2,S3='#FFFDF7','#EBE4D6','#D3C8B5'
def minaret(x,base,top,w=40,lamp=False):
    h=base-top; s=rr(x-w/2,top+h*.2,w,h*.8,3,S1)+rr(x-w/2,top+h*.2,w*.34,h*.8,3,S2)
    for k,e in ((.44,1.5),(.72,1.62)): y=top+h*k; s+=pa(f'M{f(x-w*.5)} {f(y+18)} L{f(x-w*e/2)} {f(y)} H{f(x+w*e/2)} L{f(x+w*.5)} {f(y+18)} Z',S3)+rr(x-w*e/2,y-12,w*e,14,3,S1)+rr(x-w*e/2,y-12,w*e*.36,14,3,S2)+pa(arch(x-w*.16,y-44,w*.32,30),'#FFDF94' if lamp else S3)
    s+=rr(x-w*.36,top+h*.12,w*.72,h*.1,3,S1)+rr(x-w*.36,top+h*.12,w*.24,h*.1,3,S2)+pa(arch(x-w*.12,top+h*.14,w*.24,h*.08),'#FFDF94' if lamp else S3)+rr(x-w*.5,top+h*.2,w,9,3,S3)
    return s+pa(f'M{f(x-w*.4)} {f(top+h*.12)} Q{f(x-w*.42)} {f(top+h*.06)} {f(x)} {f(top+h*.015)} Q{f(x+w*.42)} {f(top+h*.06)} {f(x+w*.4)} {f(top+h*.12)} Z','#8FA3A0')+pa(f'M{f(x)} {f(top+h*.015)} Q{f(x+w*.42)} {f(top+h*.06)} {f(x+w*.4)} {f(top+h*.12)} H{f(x+w*.06)} Q{f(x+w*.12)} {f(top+h*.06)} {f(x)} {f(top+h*.015)} Z','#B5C6C1')+rr(x-2.5,top-h*.03,5,h*.05,2,'#8FA3A0')
def keel(x,y,w,h): return f'M{f(x)} {f(y+h)} V{f(y+w*.62)} Q{f(x)} {f(y+w*.22)} {f(x+w/2)} {f(y)} Q{f(x+w)} {f(y+w*.22)} {f(x+w)} {f(y+w*.62)} V{f(y+h)} Z'
def arcade(x0,x1,y,base,bay=120,lamp=False,quiet=False): # two storeys of pointed arches under a crest
    h=base-y; hole,deep,up=(('#FFE3A3','#F6C978','#FFE9BE') if lamp else ('#D9D3C8','#CBC3B5','#E2DCD0') if quiet else ('#C9BBA8','#B09E89','#D8CDBD')); s=''
    x=x0
    while x<x1: s+=pa(f'M{f(x+4)} {f(y+2)} V{f(y-10)} Q{f(x+4)} {f(y-22)} {f(x+12)} {f(y-28)} Q{f(x+20)} {f(y-22)} {f(x+20)} {f(y-10)} V{f(y+2)} Z',S1); x+=24
    s+=rr(x0,y,x1-x0,h,0,S1)+rr(x0,y,x1-x0,h*.05,0,S2)+rr(x0,y+h*.385,x1-x0,h*.035,0,S2)+rr(x0,y+h*.42,x1-x0,h*.012,0,S3)
    n=int(round((x1-x0)/bay)); b=(x1-x0)/n
    for i in range(n):
        x=x0+i*b
        for k in (0,1): u=x+b*(.12+k*.4); s+=pa(keel(u,y+h*.11,b*.34,h*.245),S3)+pa(keel(u+b*.03,y+h*.135,b*.28,h*.22),up)
        s+=pa(keel(x+b*.1,y+h*.455,b*.8,h*.545),S3)+pa(keel(x+b*.14,y+h*.49,b*.72,h*.51),hole)+pa(f'M{f(x+b*.14)} {f(base)} V{f(y+h*.49+b*.45)} Q{f(x+b*.14)} {f(y+h*.49+b*.16)} {f(x+b*.5)} {f(y+h*.49)} Q{f(x+b*.3)} {f(y+h*.6)} {f(x+b*.3)} {f(y+h*.72)} V{f(base)} Z',deep)
        s+=ln(f'M{f(x+b*.5)} {f(y+h*.5)} V{f(y+h*.62)}','#A89A86',2.5)+pa(f'M{f(x+b*.5-b*.05)} {f(y+h*.62)} h{f(b*.1)} l{f(-b*.02)} {f(h*.075)} h{f(-b*.06)} Z','#FFF3C4' if lamp else '#F7EFDC')
        s+=rr(x-b*.07,y+h*.7,b*.14,h*.035,3,S2)+rr(x-b*.08,base-h*.045,b*.16,h*.05,3,S2)+star8(x,y+h*.52,b*.045,S3)
    return s
def marble(y,rings=False): # pale marble, its joints running to the far middle
    s=rr(-10,y,W+20,H-y+20,0,'#FBF3E2')+rr(-10,y,W+20,16,0,'#E2D3B4')+rr(-10,y+16,W+20,16,0,'#EFE3C9')
    for i in range(-13,14): s+=ln(f'M{f(960+i*92)} {y+32} L{f(960+i*330)} {H+20}','#EADCBF',3,.7)
    v=y+32; k=26
    while v<H-60: s+=rr(-10,v,W+20,3,0,'#EADCBF',.7); v+=k; k*=1.33
    return s
def mataf(lamp): # the ring of white marble round the Kaaba
    s=el(960,612,800,84,'#EADFC8')+el(960,612,792,81,'#FFFDF6')+el(960,612,590,60,'#F1E6CF')+el(960,609,574,55,'#FFFCF2')+el(960,606,360,35,'#EFE3CA')+el(960,604,346,32,'#FFFDF6')
    return s+''.join(star8(960+690*math.cos(a),614+72*math.sin(a),13,'#E6D6B4') for a in [i*math.pi/14 for i in range(28)])
def end(s,t,c): return s+f'<defs>'+lin('bt',[(0,c,0),(.75,c,1),(1,c,1)])+lin('tp',[(0,SKY[t][0],1),(.15,SKY[t][0],1),(1,SKY[t][0],0)])+f'</defs><rect x="-10" y="0" width="{W+20}" height="52" fill="url(#tp)"/><rect x="-10" y="900" width="{W+20}" height="190" fill="url(#bt)"/>' # the bottom edge: the app's own ground colour
def court(t,sun,clouds,lamp=False):
    towers=lambda L:''.join(minaret(x,600,y,w,L) for x,y,w in ((330,84,46),(560,140,38),(1360,140,38),(1590,84,46)))+arcade(-20,W+20,372,604,118,L)
    return sky(t,sun,clouds,(1475,150))+lit(far(91,300)+rr(-10,350,W+20,260,0,'#B9B8BC'),t)+HOUSE(t,towers,lamp)+ground(marble(600)+mataf(lamp),t,'marble')+(f'<ellipse cx="960" cy="612" rx="560" ry="56" fill="#FFE7AE" fill-opacity=".16"/>' if lamp else '')+el(930,602,200,20,'#5A4A3A',0,.28)+g(kaaba(238),960,592)
def HOUSE(t,fn,lamp): # a building in the scene's light, its lamplit openings kept bright
    if not lamp: return lit(fn(False),t)
    K={'#FFE3A3':'@1@','#F6C978':'@2@','#FFE9BE':'@3@','#FFF3C4':'@4@','#FFDF94':'@5@'}; s=fn(True)
    for a,b in K.items(): s=s.replace(a,b)
    s=lit(s,t)
    for a,b in K.items(): s=s.replace(b,a)
    return s
def ihram(t):
    s=sky(t,(1590,215),((590,170,.62),(1130,110,.46)))+lit(far(11)+mount(430,1190,770,352,seed=12),t)+ground(sand(2),t)+lit(''.join(date(x,y,h) for x,y,h in ((236,568,96),(300,574,124),(362,566,92),(1500,572,104),(1566,580,136),(1650,570,110),(1742,584,150),(1836,572,118),(1900,582,140)))+''.join(scrub(x,y,u) for x,y,u in ((268,590,20),(420,584,18),(1460,592,20),(1610,600,24),(1790,604,24),(700,580,16),(1120,582,16))),t)
    return s
def tawaf(t): return court(t,(1475,170),((760,130,.5),(1160,84,.42)),t=='night')
def zamzam(t):
    n=t=='night'; return sky(t,(1625,176),((1130,146,.4),(620,130,.36)),(1615,172),mk=.4)+lit(far(95,296),t)+HOUSE(t,lambda L:''.join(minaret(x,560,y,44,L) for x,y in ((1420,64),(1810,100)) )+arcade(-20,W+20,316,622,163,L,True),n)+ground(marble(618),t,'marble')
def sai(t):
    n=t=='night'; return sky(t,None,((520,112,.32),(1300,104,.28)),(1640,136),mk=.3)+HOUSE(t,lambda L:arcade(-20,W+20,206,436,122,L),n)+ground(marble(432),t,'marble')
def trim(t):
    n=t=='night'; s=sky(t,(1600,200),((440,150,.56),(960,120,.44)))+lit(far(17,440)+mount(60,700,330,392,556,seed=18)+mount(1180,1900,1560,372,556,seed=19),t)
    s+=HOUSE(t,lambda L:''.join(minaret(x,560,y,34,L) for x,y in ((640,214),(1280,214)))+arcade(520,1400,428,562,88,L),n)+ground(marble(556),t,'marble')
    return s+lit(''.join(rr(x-34,y-6,68,34,8,'#D9CDB6')+rr(x-34,y-6,24,34,8,'#C3B59B')+rr(x-40,y-14,80,14,6,'#EFE6D4')+g(palm(h,h/125),x,y-12) for x,y,h in ((430,606,120),(1490,606,120),(1700,634,150))),t)
def mina(t='dawn'):
    return sky(t,(470,262),((980,130,.56),(1440,170,.44)))+lit(far(23)+mount(-220,520,110,300,seed=31)+mount(1290,2160,1760,214,seed=32)+camp(1560,1930,524,64,3,.12)+sand(3)+''.join(scrub(x,y,u) for x,y,u in ((520,574,18),(1300,580,20),(1640,596,22),(1860,606,24))),t)
def arafat(t='day'):
    return sky(t,(1600,215),((560,170,.62),(1240,120,.46)))+lit(far(41)+camp(1290,1500,562,78,1)+camp(1650,1930,564,82,1)+camp(540,760,564,80,1)+sand(4)+''.join(neem(*v) for v in ((520,612,118,'green'),(700,650,140,'sage'),(1190,622,112,'sage'),(1318,656,148,'green'),(1676,612,116,'sage'),(1836,668,172,'green')))+''.join(scrub(x,y,u) for x,y,u in ((600,640,22),(900,610,18),(1250,664,24),(1740,650,24))),t)
MZ=[(.14,.34),(.29,.26),(.44,.38),(.58,.27),(.72,.40),(.9,.44)]
def muz(t='night'):
    q=random.Random(13); s=sky(t,moon=(1560,170),clear=MZ)+lit(far(6,476)+mount(-260,420,60,420,seed=52)+mount(1500,2200,1860,440,seed=53),t)+ground(sand(6),t,'stony')
    s+=''.join(ci(x,y,9,'#FFE3A3',.25)+ci(x,y,3.6,'#FFE9BE') for x,y in [(q.uniform(240,W-120),HZ+q.uniform(2,20)) for _ in range(44)])
    return s
def jam(t='dawn'):
    return sky(t,(560,250),((1110,130,.52),(1480,150,.42)))+lit(far(51)+mount(-260,560,120,292,seed=54)+mount(1290,2140,1740,240,seed=55)+camp(1540,1930,526,62,3,.1)+sand(5)+''.join(scrub(x,y,u) for x,y,u in ((470,578,18),(1330,580,18),(1700,600,22))),t)
def sac(t='day'):
    return sky(t,(1600,200),((600,150,.58),(1230,110,.46)))+lit(far(61)+mount(1400,2160,1800,270,seed=62)+camp(1610,1930,524,62,2,.1)+camp(360,900,562,78,1)+sand(7)+neem(1690,656,140)+neem(1856,628,118,'sage')+''.join(scrub(x,y,u) for x,y,u in ((330,582,18),(930,580,18),(1560,612,22),(1780,664,24))),t)
def shave(t='day'):
    return sky(t,(1580,212),((720,150,.56),(1200,100,.42)))+lit(far(71)+mount(-260,500,90,290,seed=72)+mount(1430,2180,1820,276,seed=73)+camp(1050,1450,562,76,1)+sand(8)+neem(1690,650,146)+neem(1846,622,120,'sage')+''.join(scrub(x,y,u) for x,y,u in ((540,576,18),(1500,600,22),(1770,656,24))),t)
def ifadah(t='sunset'): return court(t,(1475,226),((760,130,.5),(1160,90,.42)))
def days(t='day'):
    return sky(t,(1610,185),((680,140,.54),(1240,96,.42)))+lit(far(81)+mount(560,1250,900,392,seed=83)+mount(1460,2140,1850,284,seed=82)+camp(1640,1930,526,62,2,.1)+camp(1010,1390,562,72,1)+camp(230,620,562,74,1)+sand(9)+''.join(scrub(x,y,u) for x,y,u in ((640,580,18),(1430,586,20),(1200,592,18))),t)
def wada(t='sunset'): return court(t,(1475,262),((760,130,.5),(1160,90,.42)),True)
DAY={'ihram':ihram,'tawaf':tawaf,'zamzam':zamzam,'sai':sai,'trim-umrah':trim}
ALL=dict([(k,lambda fn=v:fn('day')) for k,v in DAY.items()]+[('mina',mina),('arafat',arafat),('muzdalifah',muz),('jamarat-aqabah',jam),('sacrifice',sac),('shave-trim',shave),('tawaf-ifadah',ifadah),('days-mina',days),('tawaf-wada',wada)])
TOD={'mina':'dawn','jamarat-aqabah':'dawn','muzdalifah':'night','tawaf-ifadah':'sunset','tawaf-wada':'sunset'}
if __name__=='__main__':
    import json; B=json.load(open('bottoms.json'))
    for k,fn in ALL.items(): write('day-'+k,end(fn(),TOD.get(k,'day'),B['now/'+k]))
    for k,fn in DAY.items(): write('night-'+k,end(fn('night'),'night',B['now-umrah/'+k]))
