from kit import *
HW,H,N=1920,1080,5; W=HW*N; ids=['desert','farm','garden','sky','hills']; R=random.Random(11)
C={ # sky, low sky, far, far2, mid, near, path
'desert':('#F9DFB4','#FCEFD6','#EFD3A0','#E6C388','#DDB273','#EDD095','#F8E6BF'),
'farm':('#C9E6F5','#E6F4F5','#C4DFB0','#B0D498','#98C67C','#B4D985','#EBDCAE'),
'garden':('#C6E7F6','#E6F5F3','#BADDAA','#A3D192','#86C077','#A5D883','#EFE0B4'),
'sky':('#BFE3F6','#E2F3F5','#B2D7AC','#98C993','#78B674','#96CD7D','#E6D6A8'),
'hills':('#CFE0F2','#EAF1F6','#BCCBD8','#A2BCAE','#89AF8C','#A9CB93','#DDD2B4')}
def grad(i,k):
    s=''
    for j,h in enumerate(ids):
        for e in (.2,.8): s+=f'<stop offset="{(j+e)/N:.4f}" stop-color="{C[h][k]}"/>'
    return f'<linearGradient id="{i}" gradientUnits="userSpaceOnUse" x1="0" y1="0" x2="{W}" y2="0">{s}</linearGradient>'
defs='<defs>'+''.join(grad('g%d'%k,k) for k in range(7))+'</defs>'
def wt(x,h): return max(0,1-abs(x/HW-.5-ids.index(h)))
def hab(x): return ids[min(4,max(0,int(x//HW)))]
def ridge(fn,c,o=1): return pa(f'M-60 {H} '+' '.join(f'L{x} {fn(x):.1f}' for x in range(-60,W+61,30))+f' L{W+60} {H} Z',c,o)
far=lambda x: 490-24*math.sin(x/300+.4)-14*math.sin(x/150+1.7)-26*wt(x,'garden')
far2=lambda x: 556-22*math.sin(x/230+2.1)-12*math.sin(x/115+.2)-34*wt(x,'garden')
mid=lambda x: 612-20*math.sin(x/260+.9)-9*math.sin(x/120+2.4)-52*wt(x,'garden')
near=lambda x: 662-9*math.sin(x/210+1.1)-5*math.sin(x/97+.3)-74*wt(x,'garden')
trail=lambda x: 884+30*math.sin(x/340+.6)+12*math.sin(x/170)
S=[defs]; add=S.append
# ---- things, foot at 0,0 ----
TREE=dict(sage=('#8FC08A','#A4CE9C','#B9DBB0'),green=('#4F9A57','#66B062','#82C678'),deep=('#3F8A55','#55A263','#72B97A'),lime=('#6FAE4E','#88C262','#A5D67F'),blossom=('#E58FA6','#F2A9BB','#F9C7D2'),pale=('#A9CFA6','#B8DAB3','#C8E4C2'),mist=('#9DB8B4','#ACC5C0','#BDD2CD'))
def tree(h,c='green',fruit=None,trunk='#9A6B43'):
    d,m,l=TREE[c]; s=pa(f'M{f(-h*.05)} 0 Q{f(-h*.03)} {f(-h*.3)} {f(-h*.045)} {f(-h*.5)} H{f(h*.045)} Q{f(h*.03)} {f(-h*.3)} {f(h*.06)} 0 Z',trunk)+ln(f'M0 {f(-h*.34)} L{f(h*.13)} {f(-h*.5)}',trunk,h*.035)
    for dx,dy,r,q in ((-.19,-.56,.2,d),(.2,-.58,.2,d),(0,-.54,.2,d),(-.13,-.74,.22,m),(.15,-.74,.22,m),(.02,-.62,.2,m),(.06,-.84,.17,l),(.2,-.72,.12,l)): s+=el(dx*h,dy*h,r*h,r*h*.92,q)
    if fruit:
        for dx,dy in ((-.22,-.62),(-.02,-.56),(.2,-.55),(-.08,-.76),(.12,-.8),(.27,-.7)): s+=ci(dx*h,dy*h,h*.028,fruit)
    return s
def bigtree(h):
    d,m,l=TREE['green']; t,td='#94643F','#7A4F30'
    s=pa(f'M{f(-h*.13)} 0 Q{f(-h*.05)} {f(-h*.06)} {f(-h*.055)} {f(-h*.44)} L{f(-h*.3)} {f(-h*.62)} L{f(-h*.27)} {f(-h*.66)} L{f(-h*.02)} {f(-h*.54)} L{f(h*.26)} {f(-h*.68)} L{f(h*.29)} {f(-h*.63)} L{f(h*.065)} {f(-h*.44)} Q{f(h*.05)} {f(-h*.06)} {f(h*.14)} 0 Q0 {f(-h*.03)} {f(-h*.13)} 0 Z',t)
    s+=pa(f'M{f(-h*.13)} 0 Q{f(-h*.05)} {f(-h*.06)} {f(-h*.055)} {f(-h*.44)} L{f(-h*.01)} {f(-h*.44)} Q{f(-h*.02)} {f(-h*.1)} {f(-h*.05)} {f(-h*.015)} Z',td)+el(h*.03,-h*.25,h*.022,h*.035,td)
    for dx,dy,rx,ry,q in ((-.4,-.64,.2,.14,d),(.4,-.66,.2,.14,d),(-.2,-.6,.2,.13,d),(.2,-.6,.2,.13,d),(0,-.66,.3,.18,d),(-.3,-.75,.23,.16,m),(.3,-.76,.23,.16,m),(0,-.74,.26,.17,m),(-.12,-.87,.24,.15,m),(.16,-.87,.24,.15,m),(.1,-.94,.17,.1,l),(.34,-.82,.13,.085,l),(-.2,-.88,.12,.075,l)): s+=el(dx*h,dy*h,rx*h,ry*h,q)
    for dx,dy,a in ((-.36,-.62,20),(-.1,-.7,-15),(.08,-.62,10),(.3,-.66,-20),(-.22,-.76,0),(.2,-.78,15),(0,-.84,-10)): s+=leafp(h*.05,h*.02,l,90+a,dx*h,dy*h)
    return s
def pine(h,c=('#3F7F5C','#559A70')):
    s=rr(-h*.035,-h*.16,h*.07,h*.16,3,'#8A5E3C')
    for i,(w,y0,y1) in enumerate(((.27,-.1,-.48),(.22,-.34,-.72),(.165,-.58,-.98))):
        s+=pa(f'M0 {f(y1*h)} Q{f(w*h*.45)} {f((y0*.4+y1*.6)*h)} {f(w*h)} {f(y0*h)} Q0 {f((y0+.05)*h)} {f(-w*h)} {f(y0*h)} Q{f(-w*h*.45)} {f((y0*.4+y1*.6)*h)} 0 {f(y1*h)} Z',c[1])
        s+=pa(f'M0 {f(y1*h)} Q{f(-w*h*.08)} {f((y0*.6+y1*.4)*h)} {f(-w*h*.25)} {f((y0+.018)*h)} Q{f(-w*h*.7)} {f((y0+.012)*h)} {f(-w*h)} {f(y0*h)} Q{f(-w*h*.45)} {f((y0*.4+y1*.6)*h)} 0 {f(y1*h)} Z',c[0])
    return s
def bush(w,c='green',dots=None):
    d,m,l=TREE[c]; s=el(-w*.3,-w*.17,w*.24,w*.2,d)+el(w*.3,-w*.17,w*.24,w*.2,d)+el(0,-w*.26,w*.3,w*.28,m)+el(-w*.02,-w*.1,w*.42,w*.13,d)+el(w*.1,-w*.36,w*.14,w*.11,l)
    s=clip(rect(-w,-w,2*w,w),s)
    if dots:
        for dx,dy in ((-.32,-.2),(-.12,-.34),(.04,-.18),(.2,-.24),(.36,-.16),(-.02,-.46)): s+=ci(dx*w,dy*w,w*.045,dots)
    return s
def rock(w,c=('#8E98A6','#A9B2BE','#C6CDD6')):
    return pa(f'M{f(-w*.5)} 0 Q{f(-w*.52)} {f(-w*.3)} {f(-w*.26)} {f(-w*.42)} Q{f(w*.02)} {f(-w*.58)} {f(w*.26)} {f(-w*.38)} Q{f(w*.52)} {f(-w*.24)} {f(w*.5)} 0 Z',c[1])+pa(f'M{f(-w*.5)} 0 Q{f(-w*.52)} {f(-w*.3)} {f(-w*.26)} {f(-w*.42)} Q{f(-w*.3)} {f(-w*.18)} {f(-w*.16)} 0 Z',c[0])+pa(f'M{f(-w*.04)} {f(-w*.45)} Q{f(w*.14)} {f(-w*.48)} {f(w*.28)} {f(-w*.33)} Q{f(w*.14)} {f(-w*.3)} {f(-w*.04)} {f(-w*.45)} Z',c[2])
SAND=('#C99E63','#DDB67C','#EFD09E')
def tuft(u,c='#6DB05C',d='#57994A'): return ''.join(leafp(u*L,u*.17,k,a) for a,L,k in ((-38,.75,d),(36,.8,d),(-16,1.05,c),(14,1.1,c),(0,.9,d)))
def flower(h,c,mid='#FFD66B'):
    r=h*.2; return ln(f'M0 0 Q{f(h*.05)} {f(-h*.4)} 0 {f(-h*.8)}','#57994A',h*.07)+leafp(h*.42,h*.09,'#6DB05C',52,0,-h*.12)+leafp(h*.36,h*.09,'#6DB05C',-52,0,-h*.2)+''.join(ci(r*.85*math.cos(a),-h*.82+r*.85*math.sin(a),r*.62,c) for a in [i*1.2566-1.57 for i in range(5)])+ci(0,-h*.82,r*.48,mid)
def tulip(h,c,d): return ln(f'M0 0 V{f(-h*.7)}','#57994A',h*.07)+leafp(h*.6,h*.1,'#6DB05C',24)+leafp(h*.5,h*.1,'#57994A',-26)+pa(f'M{f(-h*.15)} {f(-h*.98)} Q{f(-h*.2)} {f(-h*.62)} 0 {f(-h*.62)} Q{f(h*.2)} {f(-h*.62)} {f(h*.15)} {f(-h*.98)} L{f(h*.06)} {f(-h*.84)} L0 {f(-h)} L{f(-h*.06)} {f(-h*.84)} Z',c)+pa(f'M{f(-h*.15)} {f(-h*.98)} Q{f(-h*.2)} {f(-h*.62)} 0 {f(-h*.62)} Q{f(-h*.1)} {f(-h*.76)} {f(-h*.06)} {f(-h*.84)} Z',d)
def sunflower(h): return ln(f'M0 0 Q{f(h*.06)} {f(-h*.4)} 0 {f(-h*.8)}','#57994A',h*.05)+leafp(h*.34,h*.1,'#6DB05C',58,0,-h*.2)+leafp(h*.34,h*.1,'#57994A',-58,0,-h*.34)+''.join(leafp(h*.2,h*.055,('#F6C445','#F2B233')[i%2],i*30,0,-h*.8) for i in range(12))+ci(0,-h*.8,h*.1,'#8A5A34')+ci(h*.015,-h*.815,h*.07,'#A56F42')
def tent(w,c='#C9574A',d='#A8453B',e='#FFF1D6'):
    h=w*.56; s=ln(f'M0 {f(-h)} V{f(-h*1.16)}','#8A5E3C',w*.022)
    s+=pa(f'M0 {f(-h)} Q{f(w*.2)} {f(-h*.44)} {f(w*.5)} 0 H{f(-w*.5)} Q{f(-w*.2)} {f(-h*.44)} 0 {f(-h)} Z',c)+pa(f'M0 {f(-h)} Q{f(-w*.2)} {f(-h*.44)} {f(-w*.5)} 0 H{f(-w*.24)} Q{f(-w*.1)} {f(-h*.5)} 0 {f(-h)} Z',d)
    for a in (.26,.62): s+=pa(f'M0 {f(-h)} Q{f(w*.2*a)} {f(-h*.46)} {f(w*.5*a+w*.02)} 0 H{f(w*.5*a+w*.09)} Q{f(w*.2*a+w*.04)} {f(-h*.46)} 0 {f(-h)} Z',e)
    return s+pa(f'M{f(-w*.02)} {f(-h*.66)} Q{f(w*.02)} {f(-h*.3)} {f(w*.1)} 0 H{f(-w*.16)} Q{f(-w*.05)} {f(-h*.3)} {f(-w*.02)} {f(-h*.66)} Z','#7A3A2E')
def well(w): return pa(f'M{f(-w*.42)} {f(-w*.4)} V{f(-w*.05)} Q0 {f(w*.1)} {f(w*.42)} {f(-w*.05)} V{f(-w*.4)} Z','#CDB48A')+pa(f'M{f(-w*.42)} {f(-w*.4)} V{f(-w*.05)} Q{f(-w*.3)} 0 {f(-w*.18)} {f(w*.015)} V{f(-w*.4)} Z','#B0946A')+''.join(rr(a*w,b*w,w*.15,w*.08,w*.03,'#DEC89F') for a,b in ((-.12,-.27),(.1,-.27),(-.02,-.15),(.2,-.15),(-.32,-.2)))+el(0,-w*.4,w*.42,w*.12,'#DEC89F')+el(0,-w*.4,w*.31,w*.08,'#5E8FC4')+rr(-w*.4,-w*1.02,w*.055,w*.62,3,'#8A5E3C')+rr(w*.345,-w*1.02,w*.055,w*.62,3,'#8A5E3C')+pa(f'M{f(-w*.54)} {f(-w*.96)} L0 {f(-w*1.26)} L{f(w*.54)} {f(-w*.96)} Z','#C77A4A')+pa(f'M{f(-w*.54)} {f(-w*.96)} L0 {f(-w*1.26)} L{f(-w*.1)} {f(-w*.96)} Z','#A9603A')+ln(f'M0 {f(-w*.96)} V{f(-w*.66)}','#F2E2C0',w*.02)+pa(f'M{f(-w*.09)} {f(-w*.68)} H{f(w*.09)} L{f(w*.065)} {f(-w*.52)} H{f(-w*.065)} Z','#A06C42')
def barn(w):
    h=w*.78; s=pa(f'M{f(-w*.5)} 0 V{f(-h*.52)} L{f(-w*.33)} {f(-h*.84)} L0 {f(-h)} L{f(w*.33)} {f(-h*.84)} L{f(w*.5)} {f(-h*.52)} V0 Z','#D2574B')+pa(f'M{f(-w*.5)} 0 V{f(-h*.52)} L{f(-w*.33)} {f(-h*.84)} V0 Z','#B4433A')
    s+=''.join(ln(f'M{f(x*w)} 0 V{f(-h*.5)}','#B4433A',w*.008,.6) for x in (-.2,-.1,.2,.3,.4))
    s+=ln(f'M{f(-w*.55)} {f(-h*.5)} L{f(-w*.34)} {f(-h*.87)} L0 {f(-h*1.03)} L{f(w*.34)} {f(-h*.87)} L{f(w*.55)} {f(-h*.5)}','#FFF4E0',w*.045)
    s+=rr(-w*.2,-h*.46,w*.4,h*.46,4,'#FFF4E0')+rr(-w*.175,-h*.43,w*.17,h*.43,2,'#B4433A')+rr(w*.005,-h*.43,w*.17,h*.43,2,'#C64D42')
    for a in (-.175,.005): s+=ln(f'M{f(a*w+3)} {f(-h*.42)} L{f((a+.17)*w-3)} {f(-3)} M{f((a+.17)*w-3)} {f(-h*.42)} L{f(a*w+3)} {f(-3)}','#FFF4E0',w*.018)
    return s+pa(arch(-w*.09,-h*.8,w*.18,h*.2),'#FFF4E0')+pa(arch(-w*.065,-h*.77,w*.13,h*.165),'#6E3A2A')+rr(-w*.075,-h*.665,w*.15,h*.06,4,'#F2C65A')
def silo(w,h): return rr(-w/2,-h,w,h,4,'#C9D3DD')+rr(-w/2,-h,w*.28,h,4,'#AAB7C4')+''.join(rr(-w/2,-h*k,w,h*.018,2,'#AAB7C4') for k in (.25,.5,.75))+pa(f'M{f(-w*.54)} {f(-h)} Q{f(-w*.5)} {f(-h-w*.6)} 0 {f(-h-w*.62)} Q{f(w*.5)} {f(-h-w*.6)} {f(w*.54)} {f(-h)} Z','#D2574B')+pa(f'M{f(-w*.54)} {f(-h)} Q{f(-w*.5)} {f(-h-w*.6)} 0 {f(-h-w*.62)} Q{f(-w*.26)} {f(-h-w*.4)} {f(-w*.24)} {f(-h)} Z','#B4433A')
def windmill(h):
    s=pa(f'M{f(-h*.16)} 0 L{f(-h*.09)} {f(-h*.62)} H{f(h*.09)} L{f(h*.16)} 0 Z','#FFF4E0')+pa(f'M{f(-h*.16)} 0 L{f(-h*.09)} {f(-h*.62)} H{f(-h*.03)} L{f(-h*.06)} 0 Z','#E9D6B4')+pa(f'M{f(-h*.12)} {f(-h*.61)} Q{f(-h*.1)} {f(-h*.76)} 0 {f(-h*.77)} Q{f(h*.1)} {f(-h*.76)} {f(h*.12)} {f(-h*.61)} Z','#C77A4A')+pa(arch(-h*.04,-h*.17,h*.08,h*.17),'#A06C42')+rr(-h*.025,-h*.42,h*.05,h*.07,3,'#7FB2D9')
    for a in (20,110,200,290): s+=g(rr(-h*.007,-h*.42,h*.014,h*.42,2,'#8A5E3C')+rr(h*.007,-h*.41,h*.075,h*.3,3,'#FFFFFF')+''.join(rr(h*.007,-h*(.41-k*.06),h*.075,h*.008,0,'#C9B48E') for k in range(1,5)),0,-h*.64,1,a)
    return s+ci(0,-h*.64,h*.022,'#8A5E3C')
def house(w): return rr(-w*.42,-w*.42,w*.84,w*.42,4,'#FFF1D6')+rr(-w*.42,-w*.42,w*.16,w*.42,4,'#E9D6B4')+rr(w*.16,-w*.86,w*.1,w*.22,3,'#C77A4A')+pa(f'M{f(-w*.52)} {f(-w*.4)} L{f(-w*.26)} {f(-w*.74)} H{f(w*.26)} L{f(w*.52)} {f(-w*.4)} Z','#7FA8C9')+pa(f'M{f(-w*.52)} {f(-w*.4)} L{f(-w*.26)} {f(-w*.74)} H{f(-w*.1)} L{f(-w*.3)} {f(-w*.4)} Z','#668FB2')+pa(arch(-w*.08,-w*.28,w*.16,w*.28),'#A06C42')+''.join(rr(x*w,-w*.27,w*.14,w*.13,4,'#FFFFFF')+rr(x*w+w*.012,-w*.258,w*.116,w*.106,3,'#9FD0F5')+rr(x*w-w*.01,-w*.145,w*.16,w*.035,3,'#D2574B') for x in (-.32,.18))
def hayroll(w): return rr(-w*.5,-w*.62,w*.72,w*.62,w*.28,'#E3BE66')+ln(f'M{f(-w*.36)} {f(-w*.1)} H{f(w*.12)} M{f(-w*.42)} {f(-w*.3)} H{f(w*.1)} M{f(-w*.34)} {f(-w*.5)} H{f(w*.12)}','#CFA448',w*.03)+el(w*.2,-w*.31,w*.24,w*.31,'#F3D98F')+el(w*.2,-w*.31,w*.15,w*.2,'#E3BE66')+el(w*.2,-w*.31,w*.07,w*.1,'#F3D98F')
def fence(n,s=60): return rr(-6,-44,n*s+12,10,5,'#C99565')+rr(-6,-22,n*s+12,10,5,'#C99565')+''.join(pa(f'M{i*s-8} 0 V-52 L{i*s} -64 L{i*s+8} -52 V0 Z','#DDB082')+rr(i*s-8,-52,5,52,0,'#B98253') for i in range(n+1))
def pumpkin(w): return ''.join(el(x*w,-w*.32,w*.2,w*.31,c) for x,c in ((-.3,'#D9762E'),(.3,'#E98B3E'),(-.15,'#E98B3E'),(.15,'#F29A4A'),(0,'#F2A65A')))+rr(-w*.04,-w*.76,w*.09,w*.17,4,'#6D9A4A')
def cabbage(w): return el(0,-w*.26,w*.46,w*.27,'#6FA85A')+el(0,-w*.33,w*.33,w*.27,'#94C878')+el(w*.03,-w*.38,w*.2,w*.18,'#BCE0A0')+ln(f'M0 {f(-w*.12)} V{f(-w*.5)} M0 {f(-w*.26)} L{f(w*.15)} {f(-w*.4)} M0 {f(-w*.26)} L{f(-w*.15)} {f(-w*.4)}','#E3F2D3',w*.03)
def rows(w,h,c,k): # a ploughed bed seen from above, with plants
    s=pa(f'M{f(-w*.44)} {f(-h)} H{f(w*.44)} L{f(w*.5)} 0 H{f(-w*.5)} Z','#A9764C')+pa(f'M{f(-w*.46)} {f(-h*.62)} H{f(w*.46)} L{f(w*.475)} {f(-h*.44)} H{f(-w*.475)} Z','#94643F')
    for j,(y,q) in enumerate(((-.66,.82),(-.08,1))):
        for i in range(k): s+=g(c(w/k*.62*q),(-.41+.82*i/(k-1))*w*(.95+.05*j),y*h)
    return s
def hive(w): return rr(-w*.42,-w*.12,w*.84,w*.09,4,'#8A5E3C')+rr(-w*.34,-w*.05,w*.07,w*.2,2,'#8A5E3C')+rr(w*.27,-w*.05,w*.07,w*.2,2,'#8A5E3C')+''.join(rr(-w*q/2,-w*(.3+i*.17),w*q,w*.19,w*.095,('#E3B25A','#F0C675')[i%2])+rr(-w*q/2,-w*(.3+i*.17),w*q*.24,w*.19,w*.095,'#C99243',.7) for i,q in enumerate((.74,.78,.7,.54,.3)))+ci(0,-w*.24,w*.07,'#6E4A2A')
def archway(w): # a rose arch
    s=''.join(rr(x*w,-w*.9,w*.06,w*.9,4,'#FFF4E0') for x in (-.42,-.28,.22,.36))+f'<path d="M{f(-w*.39)} {f(-w*.86)} A{f(w*.39)} {f(w*.4)} 0 0 1 {f(w*.39)} {f(-w*.86)}" fill="none" stroke="#FFF4E0" stroke-width="{f(w*.06)}"/><path d="M{f(-w*.25)} {f(-w*.86)} A{f(w*.25)} {f(w*.27)} 0 0 1 {f(w*.25)} {f(-w*.86)}" fill="none" stroke="#FFF4E0" stroke-width="{f(w*.05)}"/>'
    pts=[(-.35,-.1-.13*i) for i in range(7)]+[(.35*math.cos(a),-.86-.36*math.sin(a)) for a in [math.pi-i*math.pi/9 for i in range(10)]]+[(.33,-.82+.13*i) for i in range(6)]
    for i,(x,y) in enumerate(pts): s+=el(x*w,y*w,w*.085,w*.07,('#5FA55A','#7ABF6B')[i%2],i*40)
    for i,(x,y) in enumerate(pts[::2]): s+=ci(x*w,y*w,w*.04,('#F08A9B','#F9C7D2')[i%2])+ci(x*w+w*.008,y*w-w*.008,w*.018,'#FFF1D6')
    return s
def pond(w,h): 
    s=el(0,0,w*.53,h*.56,'#E9D9AC')+el(0,0,w*.5,h*.5,'#7DBDE8')+el(w*.04,h*.05,w*.42,h*.38,'#98CFF1')
    return s+''.join(ln(f'M{f(x*w)} {f(y*h)} h{f(w*.1)}','#FFFFFF',5,.65) for x,y in ((-.3,-.12),(.1,-.22),(.2,.16),(-.12,.24)))
def lily(w,fl=None): 
    s=el(0,0,w*.5,w*.2,'#57994A')+el(0,-3,w*.48,w*.18,'#7ABF6B')+pa(f'M0 -3 L{f(w*.34)} {f(-w*.17)} L{f(w*.44)} {f(-w*.08)} Z','#98CFF1')
    return s+(''.join(leafp(w*.32,w*.08,c,a,0,-w*.04) for a,c in ((-55,'#F2A9BB'),(55,'#F2A9BB'),(-28,'#F9C7D2'),(28,'#F9C7D2'),(0,'#FFE3EA'))) if fl else '')
def reeds(h): return ''.join(ln(f'M{x} 0 Q{x+4} {f(-h*.5)} {x+dx} {f(-h*k)}','#57994A',5)+(rr(x+dx-6,-h*k-h*.1,12,h*.26,6,'#8A5E3C') if c else '') for x,dx,k,c in ((-22,-10,.7,0),(-10,-4,1,1),(4,4,.8,0),(14,8,.92,1),(26,14,.6,0)))
def birdhouse(w): return ln(f'M0 {f(-w*2.2)} V{f(-w*1.1)}','#8A5E3C',5)+rr(-w*.36,-w*.76,w*.72,w*.76,6,'#F2C65A')+rr(-w*.36,-w*.76,w*.2,w*.76,6,'#DDA83E')+pa(f'M{f(-w*.52)} {f(-w*.7)} L0 {f(-w*1.16)} L{f(w*.52)} {f(-w*.7)} Z','#D2574B')+pa(f'M{f(-w*.52)} {f(-w*.7)} L0 {f(-w*1.16)} L{f(-w*.12)} {f(-w*.7)} Z','#B4433A')+ci(0,-w*.42,w*.14,'#6E4A2A')+rr(-w*.03,-w*.22,w*.06,w*.1,3,'#8A5E3C')
def nest(w): return pa(f'M{f(-w*.5)} {f(-w*.3)} Q{f(-w*.4)} 0 0 0 Q{f(w*.4)} 0 {f(w*.5)} {f(-w*.3)} Z','#A9764C')+''.join(el(x*w,-w*.32,w*.11,w*.14,c) for x,c in ((-.18,'#BFE3F6'),(.04,'#E8F4FB'),(.24,'#BFE3F6')))+ln(f'M{f(-w*.52)} {f(-w*.26)} Q0 {f(-w*.08)} {f(w*.52)} {f(-w*.28)} M{f(-w*.44)} {f(-w*.14)} Q0 {f(w*.02)} {f(w*.44)} {f(-w*.16)}','#C99565',w*.05)
def mushroom(w): return pa(f'M{f(-w*.12)} 0 L{f(-w*.09)} {f(-w*.5)} H{f(w*.09)} L{f(w*.12)} 0 Z','#FFF4E0')+pa(f'M{f(-w*.42)} {f(-w*.42)} Q{f(-w*.36)} {f(-w*.95)} 0 {f(-w*.95)} Q{f(w*.36)} {f(-w*.95)} {f(w*.42)} {f(-w*.42)} Q0 {f(-w*.3)} {f(-w*.42)} {f(-w*.42)} Z','#D9584E')+''.join(ci(x*w,y*w,w*r,'#FFF4E0') for x,y,r in ((-.18,-.62,.07),(.08,-.76,.08),(.22,-.55,.06)))
def agave(w): return ''.join(leafp(w*L,w*.11,c,a) for a,L,c in ((-70,.6,'#7FA377'),(70,.6,'#7FA377'),(-46,.72,'#93B68A'),(46,.72,'#93B68A'),(-22,.82,'#7FA377'),(22,.82,'#7FA377'),(0,.88,'#A7C79C')))
def bridge(w): return ''.join(rr(-w*.5+i*w/9,-w*.1-w*.075*math.sin(math.pi*(i+.5)/9),w/9-4,w*.2,4,('#C99565','#B98253')[i%2]) for i in range(9))+''.join(f'<path d="M{f(-w*.52)} {f(y*w)} Q0 {f((y-.17)*w)} {f(w*.52)} {f(y*w)}" fill="none" stroke="#8A5E3C" stroke-width="{f(w*.03)}" stroke-linecap="round"/>' for y in (-.2,.02))+''.join(rr(x*w-6,-w*.24-(.07*w if abs(x)<.3 else 0),12,w*.16,4,'#8A5E3C') for x in (-.48,-.16,.16,.48))
def dune(x,y,w,h,c,d): return pa(f'M{x-w*.55} {y} Q{f(x-w*.2)} {f(y-h*.35)} {x} {y-h} Q{f(x+w*.2)} {f(y-h*.4)} {f(x+w*.5)} {y} Z',c)+pa(f'M{x} {y-h} Q{f(x+w*.1)} {f(y-h*.5)} {f(x-w*.06)} {y} H{f(x-w*.55)} Q{f(x-w*.2)} {f(y-h*.35)} {x} {y-h} Z',d)
def mountain(x,y,w,h,c,d,snow=True):
    P=f'M{f(x-w*.5)} {y} L{f(x-w*.2)} {f(y-h*.62)} Q{f(x-w*.15)} {f(y-h*.66)} {f(x-w*.12)} {f(y-h*.7)} L{f(x-w*.03)} {f(y-h*.96)} Q{x} {f(y-h*1.03)} {f(x+w*.04)} {f(y-h*.95)} L{f(x+w*.18)} {f(y-h*.6)} L{f(x+w*.24)} {f(y-h*.56)} L{f(x+w*.5)} {y} Z'
    return pa(P,c)+clip(P,pa(f'M{x} {f(y-h*1.05)} L{f(x-w*.04)} {f(y-h*.7)} L{f(x+w*.02)} {f(y-h*.5)} L{f(x-w*.07)} {f(y-h*.25)} L{f(x)} {y} H{f(x-w*.6)} V{f(y-h*1.05)} Z',d)+(pa(f'M{f(x-w*.3)} {f(y-h*1.1)} H{f(x+w*.3)} L{f(x+w*.13)} {f(y-h*.71)} L{f(x+w*.07)} {f(y-h*.78)} L{f(x+w*.02)} {f(y-h*.68)} L{f(x-w*.03)} {f(y-h*.79)} L{f(x-w*.08)} {f(y-h*.7)} L{f(x-w*.16)} {f(y-h*.76)} Z','#FFFFFF')+pa(f'M{x} {f(y-h*1.05)} L{f(x-w*.03)} {f(y-h*.79)} L{f(x-w*.08)} {f(y-h*.7)} L{f(x-w*.3)} {f(y-h*.8)} Z','#E1EAF3') if snow else ''))
# ==== sky
add(rr(-60,0,W+120,H,0,'url(#g0)'))
low=lambda x: 372-26*math.sin(x/420+.5)-14*math.sin(x/190)
add(ridge(low,'url(#g1)'))
add(ci(1290,250,150,'#FFF1C4',.6)+ci(1290,250,104,'#FFE59A')+ci(1290,250,104,'#FFFFFF',.12))
for x,y,k in ((420,250,1.0),(860,190,.7),(1780,270,.8),(2280,215,1.25),(2820,290,.85),(3420,205,1.1),(4110,215,.9),(4980,240,1.15),(5520,190,.85),(6330,205,1.2),(6760,290,.8),(7380,215,1.05),(7980,235,.85),(9280,215,1.1)): add(cloud(x,y,k,o=.75 if x<1900 else .95))
# ==== far
for x,w,h in ((7740,560,230),(8160,680,330),(8660,860,430),(9120,700,330),(9540,640,280)): add(mountain(x,600,w,h,'#A9BACB','#93A7BB'))
for x,y,w,h in ((120,540,520,130),(560,540,620,170),(1050,545,560,120),(1560,545,640,150)): add(dune(x,y,w,h,'#F2D9AA','#E8C78E'))
for x,w,h in ((770,120,150),(905,84,104)): add(pa(f'M{x-w*.6} 560 L{x-w*.42} {560-h} Q{x} {560-h-14} {x+w*.42} {560-h} L{x+w*.6} 560 Z','#E3B98A')+pa(f'M{x-w*.6} 560 L{x-w*.42} {560-h} Q{x-w*.25} {560-h-10} {x-w*.12} {560-h-9} L{x-w*.2} 560 Z','#D2A373')+rr(x-w*.46,560-h*.62,w*.92,9,4,'#D2A373',.7))
add(ridge(far,'url(#g2)'))
for x in range(1960,W-60,88):
    h=hab(x); 
    if R.random()<.62: x+=R.uniform(-24,24); add(g(tree(R.uniform(62,96),'mist' if h=='hills' else 'pale',trunk='#B9A88C') if h!='hills' or R.random()<.3 else pine(R.uniform(80,120),('#93B0AA','#A6C0B8')),x,far(x)+10))
for x in range(60,1800,150): x+=R.uniform(-40,40); add(g(palm(R.uniform(62,90),.42,'#D8B98C','#CBA876',('#B9C79A','#C6D2A8','#ADBE90')),x,far(x)+8))
add(ridge(far2,'url(#g3)'))
# fields on the farm's hills
def strip(x0,x1,y0,n,c1,c2):
    return ''.join(pa(f'M{x0+i*16} {y0+i*13} Q{(x0+x1)/2} {y0+i*13-14} {x1-i*10} {y0+i*13} L{x1-i*10-8} {y0+i*13+13} Q{(x0+x1)/2} {y0+i*13-1} {x0+i*16+12} {y0+i*13+13} Z',c1 if i%2 else c2) for i in range(n))
add(strip(1990,2300,556,6,'#D8E39A','#C3D583')+strip(2560,2900,566,5,'#EBD48A','#DDBF6C')+strip(3090,3420,556,6,'#D8E39A','#C3D583')+strip(3560,3800,560,5,'#EBD48A','#DDBF6C'))
for x in range(1990,W-40,112):
    h=hab(x); u=x/HW%1; x+=R.uniform(-30,30)
    if h=='farm' and .12<u<.9 : continue
    if R.random()<.7: add(g(pine(R.uniform(120,170),('#5E8F78','#75A48C')) if h=='hills' else tree(R.uniform(100,145),'sage'),x,far2(x)+10))
add(ridge(mid,'url(#g4)'))
# ==== middle landmarks, between the animals' places
M=[]
def put(x,y,s): M.append((y,g(s,x,y)))
def shade(w): return el(0,0,w*.5,w*.05,'#3A4A2A',0,.13)
G=lambda x,d=0: near(x)+d
put(452,G(452,26),shade(200)+well(150)); 
for x,h,k in ((150,250,1),(505,300,1.1),(770,230,.9),(1010,300,1.1),(1210,270,1),(1255,210,.85),(1560,260,1),(1470,320,1.15),(1790,240,.95)): put(x,G(x,12),shade(110*k)+palm(h,k))
put(790,G(790,40),shade(300)+tent(270)); put(1650,G(1650,34),shade(250)+tent(220,'#5B86B8','#476F9E'))
put(1122,G(1122,54),pond(236,58)); put(1022,G(1022,62),g(reeds(80))); put(1212,G(1212,60),reeds(66)); put(1040,G(1040,40),agave(70)); put(1215,G(1215,40),agave(60))
for x,w in ((60,90),(610,80),(690,56),(1380,86),(1730,64),(1880,100)): put(x,G(x,22),rock(w,SAND))
# farm
F=1920
put(F+495,G(F+495,18),shade(330)+g(silo(74,250),205)+barn(300)); put(F+250,G(F+250,4),shade(110)+tree(200,'green','#E5584E')); put(F+90,G(F+90,8),tree(230,'lime'))
put(F+960,G(F+960,14),shade(150)+windmill(340)); put(F+820,G(F+820,20),shade(100)+hayroll(100)); put(F+1080,G(F+1080,28),shade(90)+hayroll(84))
put(F+1420,G(F+1420,18),shade(260)+house(250)); put(F+1235,G(F+1235,6),tree(210,'green','#E5584E')); put(F+1590,G(F+1590,8),shade(100)+tree(190,'lime','#F2B93A')); put(F+1840,G(F+1840,8),tree(240,'green','#E5584E'))
put(F+590,G(F+590,40),fence(5)); put(F+1040,G(F+1040,46),fence(4)); put(F+1660,G(F+1660,44),fence(5)); put(F+20,G(F+20,40),fence(3))
# garden
P=3840
put(P+.43*HW+20,712,shade(230)+bigtree(420)); put(P+405,G(P+405,34),shade(180)+archway(210)); put(P+110,G(P+110,34),shade(120)+hive(130)); 
for x,c,h in ((40,'blossom',230),(250,'green',190),(660,'green',200),(1010,'blossom',220),(1225,'green',210),(1500,'blossom',230),(1760,'green',220),(1890,'lime',190)): put(P+x,G(P+x,2),shade(h*.5)+tree(h,c))
for x,c,d in ((190,'green','#F08A9B'),(560,'lime',None),(980,'green','#F9C7D2'),(1130,'lime','#FFFFFF'),(1380,'green','#B79CE8'),(1600,'lime',None),(1690,'green','#F08A9B')): put(P+x,G(P+x,22),bush(130,c,d))
for i,x in enumerate((1790,1836,1880)): put(P+x,G(P+x,60+i*6),sunflower(170+(i%2)*26))
# trees
T=5760
put(T+.17*HW+30,712,shade(260)+bigtree(520)); put(T+.63*HW-20,712,shade(290)+bigtree(570))
for x,h,c in ((60,260,'deep'),(560,240,'green'),(640,300,'deep'),(900,250,'lime'),(960,310,'deep'),(1480,280,'green'),(1810,300,'deep'),(1530,210,'lime')): put(T+x,G(T+x,4),shade(h*.45)+tree(h,c))
for x,c,d in ((130,'deep',None),(500,'green','#F2C65A'),(870,'green','#F08A9B'),(1010,'lime',None),(1420,'deep','#FFFFFF'),(1580,'green',None),(1880,'lime','#F2C65A')): put(T+x,G(T+x,26),bush(140,c,d))
# hills
L=7680
fall=L+640
put(fall,G(fall,30),pa('M-150 20 Q-170 -110 -96 -190 Q-60 -232 0 -226 Q70 -236 108 -186 Q176 -100 156 20 Z','#A3ADBA')+pa('M-150 20 Q-170 -110 -96 -190 Q-70 -222 -36 -226 Q-70 -90 -46 20 Z','#8894A3')+pa('M30 -226 Q80 -230 112 -180 Q70 -186 30 -226 Z','#C2CAD4')+pa('M-34 -216 Q0 -230 34 -216 Q26 -100 48 16 H-48 Q-28 -100 -34 -216 Z','#8FCBF0')+''.join(ln(d,'#FFFFFF',7,.8) for d in ('M-14 -196 Q-10 -100 -20 -6','M12 -186 Q10 -90 22 0'))+el(0,14,96,18,'#FFFFFF',0,.75)+g(bush(90,'green'),-140,24)+g(bush(80,'deep'),150,24))
for x,h in ((50,250),(130,190),(440,230),(860,240),(1100,210),(1160,280),(1245,220),(1400,240),(1470,300),(1770,230),(1850,290)): put(L+x,G(L+x,6),shade(h*.4)+pine(h))
for x,w in ((210,110),(400,80),(1050,120),(1320,90),(1540,130),(1800,90)): put(L+x,G(L+x,28),rock(w))
M.sort(key=lambda t:t[0]); behind=[s for y,s in M if True]
add(ridge(near,'url(#g5)'))
for s in behind: add(s)
# ==== the walking path all the way through
def band(fn,a,b,c,o=1):
    up=[(x,fn(x)-a) for x in range(-60,W+61,40)]; dn=[(x,fn(x)+b) for x in range(W+60,-61,-40)]
    return pa('M'+' L'.join(f'{x} {y:.1f}' for x,y in up+dn)+' Z',c,o)
# stream from the falls to the front edge
ST='M{0} 690 Q{1} 740 {2} 800 Q{3} 870 {4} 940 Q{5} 1010 {6} 1090 H{7} Q{8} 1000 {9} 930 Q{10} 860 {11} 800 Q{12} 740 {13} 690 Z'
def stream(a): return ST.format(fall-60-a,fall-90-a,fall-30-a,fall+20-a,fall-20-a,fall-60-a,fall-20-a,fall+190+a,fall+120+a,fall+150+a,fall+190+a,fall+130+a,fall+60+a,fall+62+a)
add(band(trail,34,34,'#8A7A4A',.14)+band(trail,34,26,'url(#g6)')+band(lambda x:trail(x)+14,3,3,'#FFFFFF',.0))
for x in range(30,W,150): x+=R.uniform(-50,50); add(el(x,trail(x)+R.uniform(-16,12),R.uniform(12,24),R.uniform(5,8),'#B99F6A',0,.35))
add(pa(stream(16),'#E3DCC4')+pa(stream(0),'#8FCBF0')+''.join(ln(f'M{fall+x} {y} q24 -10 48 0','#FFFFFF',6,.7) for x,y in ((0,760),(60,840),(40,1010),(100,1050),(20,900))))
add(g(bridge(290),fall+72,trail(fall+72)+2))
# ==== the front, below the animals
Q=[]
def fr(x,y,s): Q.append((y,g(s,x,y)))
for x,y,w in ((130,1000,120),(860,985,90),(1370,1010,130)): fr(x,y,shade(w)+rock(w,SAND))
for x,y,w in ((300,985,110),(1020,1030,130),(1640,985,120),(700,1040,90)): fr(x,y,agave(w))
for x,y in ((470,1000),(560,820),(1180,830),(1500,1040),(80,840),(1240,985),(900,838),(1790,840),(420,1056)): fr(x,y,tuft(46,'#C9AE62','#B3954C'))
for x,y in ((220,790),(770,800),(1130,812),(1420,800)): fr(x,y,ln('M0 0 q40 -14 80 0 t80 0','#D9B674',6,.8))
for x,y,w,c in ((F+330,1040,360,cabbage),(F+1330,1044,360,pumpkin)): fr(x,y,rows(w,104,c,5))
fr(F+860,1030,shade(150)+hayroll(150)); fr(F+990,1040,shade(120)+hayroll(120))
P_=['#F08A9B','#FFFFFF','#F2C65A','#B79CE8','#F29A6A']
for i in range(150):
    x=R.uniform(F+30,W-30); y=R.choice([R.uniform(752,826),R.uniform(946,1066)]); h=hab(x); u=x-L
    if h=='farm' and y>900 and (150<x-F<520 or 760<x-F<1070 or 1130<x-F<1520): continue
    if h=='garden' and y>900 and 700<x-P<1240: continue
    if h=='hills' and abs(x-(fall+50))<190: continue
    r=R.random()
    if h=='garden' and r<.6: fr(x,y,''.join(g(flower(R.uniform(42,60),R.choice(P_)),dx,dy) for dx,dy in ((-26,0),(4,8),(32,-2))))
    elif r<.2: fr(x,y,''.join(g(flower(R.uniform(34,46),R.choice(P_[:4])),dx,dy) for dx,dy in ((-16,0),(14,5))))
    else: fr(x,y,tuft(R.uniform(34,52),*(('#7FB56C','#69A05A') if h=='hills' else ('#74BB5E','#5CA24C'))))
for i,x in enumerate(range(P+60,P+640,46)): fr(x,1052+(i%2)*14,tulip(92,*(('#F08A9B','#D96C80'),('#F2C65A','#DDA83E'),('#B79CE8','#9A7FD0'))[i%3]))
for i,x in enumerate(range(P+1330,P+1880,46)): fr(x,1052+(i%2)*14,tulip(92,*(('#F2C65A','#DDA83E'),('#F29A6A','#DB7E4C'),('#F08A9B','#D96C80'))[i%3]))
fr(P+970,1000,pond(520,120)+g(lily(84,1),-130,6)+g(lily(66),-40,30)+g(lily(74,1),120,-8)+g(lily(56),60,34)); fr(P+712,1024,reeds(110)); fr(P+1226,1030,reeds(96))
for x,y,w in ((T+430,1030,70),(T+480,1046,48),(T+1590,1024,64),(T+1010,1040,54),(T+1052,1052,38)): fr(x,y,mushroom(w))
for x,y,w,c,d in ((T+110,1070,210,'deep',None),(T+800,1074,220,'green','#F08A9B'),(T+1330,1072,190,'lime','#FFFFFF'),(T+1830,1074,220,'deep','#F2C65A'),(L+240,1070,200,'deep','#F2C65A'),(L+1210,1074,210,'green',None),(L+1850,1070,190,'deep',None)): fr(x,y,bush(w,c,d))
for x,y,w in ((L+430,1030,110),(L+980,1036,130),(L+1080,1050,80),(L+1560,1020,120),(L+930,812,70),(L+1330,820,64)): fr(x,y,shade(w)+rock(w))
Q.sort(key=lambda t:t[0])
for y,s in Q: add(s)
# birdhouses and a nest in the big trees
add(g(birdhouse(62),T+.17*HW+190,520)+g(birdhouse(62),T+.63*HW-250,520)+g(nest(90),T+.63*HW+170,392))
body=''.join(S)
for i,h in enumerate(ids): open(f'new/scenes/{h}.svg','w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{i*HW} 0 {HW} {H}" width="{HW}" height="{H}">{body}</svg>')
print(len(body)//1024,'KB')
