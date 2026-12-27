# Muslim discoverers: the street (6480 x 1080), the plot, the scaffold, the boat and the camel.
from kit import *
from things import *
from gates import lin,rad
import night
R=random.Random(11); W_=6480
def D(s): return f'<defs>{s}</defs>'
def hills(y,amp,n,c,seed,base=1080,x0=-100,x1=W_+100): # a soft rolling line
    q=random.Random(seed); xs=[x0+(x1-x0)*i/n for i in range(n+1)]; ys=[y-amp*q.random() for _ in xs]
    if x0>0: ys[0]=552
    if x1<W_: ys[-1]=552 # a line that starts or ends inside the street sinks to the ground there
    d=f'M{x0} {base} L{f(xs[0])} {f(ys[0])}'
    for i in range(n):
        h=(xs[i+1]-xs[i])*.42; d+=f' C{f(xs[i]+h)} {f(ys[i])} {f(xs[i+1]-h)} {f(ys[i+1])} {f(xs[i+1])} {f(ys[i+1])}'
    return pa(d+f' V{base} Z',c)
def cypress(h): return rr(-h*.03,-h*.12,h*.06,h*.12,2,'#8A5E3C')+pa(f'M0 {f(-h)} C{f(h*.13)} {f(-h*.7)} {f(h*.17)} {f(-h*.3)} {f(h*.1)} {f(-h*.1)} Q0 {f(-h*.05)} {f(-h*.1)} {f(-h*.1)} C{f(-h*.17)} {f(-h*.3)} {f(-h*.13)} {f(-h*.7)} 0 {f(-h)} Z','#5FA36A')+pa(f'M0 {f(-h)} C{f(-h*.13)} {f(-h*.7)} {f(-h*.17)} {f(-h*.3)} {f(-h*.1)} {f(-h*.1)} Q{f(-h*.05)} {f(-h*.07)} {f(-h*.01)} {f(-h*.07)} C{f(-h*.08)} {f(-h*.4)} {f(-h*.05)} {f(-h*.7)} 0 {f(-h)} Z','#4A8A58')
def reeds(k=1): return g(''.join(ln(f'M{x} 0 Q{x+b*.4} -40 {x+b} {-h}',c,5) for x,b,h,c in ((-16,-14,58,'#5E9E5A'),(-6,-4,80,'#74B56A'),(4,8,70,'#5E9E5A'),(14,18,52,'#74B56A')))+el(-10,-84,5,13,'#9A6B43')+el(12,-73,5,12,'#9A6B43'),0,0,k)
def lamp(): # a street lamp, not lit
    return rr(-15,-9,30,9,3,'#7A5A44')+rr(-4,-150,8,146,3,'#8F6B51')+ln('M0 -146 Q0 -166 22 -166 V-156','#8F6B51',6)+pa('M12 -156 H32 L36 -128 Q22 -120 8 -128 Z','#F7D98E')+pa('M12 -156 H18 L16 -125 L8 -128 Z','#E2BC66')+pa('M8 -156 L22 -168 L36 -156 Z','#7A5A44')+rr(8,-129,28,6,3,'#7A5A44')
def pots(): return g(herb(34,30,'#F28A9B'),-18,0)+g(herb(28,24,'#FFD66B'),20,0)
def bench(): return rr(-52,-34,104,11,5,'#C08A50')+rr(-52,-27,104,5,2,'#9A6A3A')+''.join(rr(x,-24,9,24,3,'#9A6A3A') for x in (-42,33))
def city():
    s=D(lin('sky',((0,'#7FC0EE',1),(.55,'#B5DDF6',1),(1,'#FBEFD8',1)),0,1)+rad('sun','#FFF3C4',.95,.12)+lin('riv',((0,'#7CC3E8',1),(1,'#4F9FD3',1)),0,1)+lin('bank',((0,'#A9D181',1),(1,'#C6DD97',1)),0,1))
    s+=rr(0,0,W_,500,0,'url(#sky)')+ci(5250,170,330,'url(#sun)')+ci(5250,170,62,'#FFE28A')+ci(5250,170,50,'#FFEDB0')
    for i,x in enumerate(range(150,6480,430)): s+=cloud(x+R.uniform(-90,90),R.choice((90,150,210,270,330))+R.uniform(-20,20),R.uniform(.7,1.5),o=R.choice((.95,.8,.65)))
    for x,y in ((720,250),(790,225),(2650,180),(2715,205),(2770,175),(4700,150),(4770,125)): s+=ln(f'M{x-20} {y-6} Q{x-9} {y-15} {x} {y} Q{x+9} {y-15} {x+20} {y-6}','#6F86A6',5)
    # far mountains, higher to the right; dunes to the left
    for x,h,w in ((3700,150,520),(4150,200,640),(4700,165,560),(5180,225,700),(5760,180,600),(6250,215,660)):
        s+=pa(f'M{x-w/2} 500 L{x-w*.16} {500-h*.72} L{x} {500-h} L{x+w*.2} {500-h*.62} L{x+w/2} 500 Z','#A9BBDD')+pa(f'M{x-w/2} 500 L{x-w*.16} {500-h*.72} L{x} {500-h} L{x-w*.06} {500-h*.5} L{x+w*.02} 500 Z','#97ABD1')+pa(f'M{x-w*.1} {500-h*.83} L{x} {500-h} L{x+w*.12} {500-h*.77} L{x+w*.05} {500-h*.72} L{x} {500-h*.8} L{x-w*.05} {500-h*.71} Z','#FFFFFF')
    s+=hills(452,70,12,'#EBD6A6',3,x1=3900)+hills(470,56,26,'#BFD59A',8,x0=2300)+hills(492,50,24,'#DCC88F',5,x1=3300)+hills(498,52,30,'#A5C884',21,x0=1900)
    # the far bank: groves of palms and trees, small in the distance
    s+=hills(526,16,40,'#8FBF74',4)
    for x in range(60,6480,108):
        t=x/W_; k=R.random(); y=532+R.uniform(-4,5); X=x+R.uniform(-30,30)
        if t<.45: s+=g(palm(R.uniform(48,74),.5),X,y) if k<.6 else g(bush(60,'sage'),X,y)
        else: s+=g(tree(R.uniform(56,80),R.choice(('sage','green','lime'))),X,y) if k<.45 else g(cypress(R.uniform(58,88)),X,y) if k<.8 else g(bush(60,'green'),X,y)
    # the river
    s+=rr(0,536,W_,134,0,'url(#riv)')+rr(0,534,W_,9,0,'#E6D49C')
    for i in range(120):
        x,y=R.uniform(0,W_),R.uniform(556,646); L=R.uniform(40,120)*(.6+(y-556)/160); s+=ln(f'M{f(x)} {f(y)} q{f(L*.25)} -6 {f(L*.5)} 0 t{f(L*.5)} 0','#CDEBFA',4,R.choice((.75,.5,.35)))
    # the near bank, where the buildings stand
    e='M-20 662 '+' '.join(f'Q{x+90} {646+(i%3)*8} {x+180} {660+(i%2)*6}' for i,x in enumerate(range(-20,6500,180)))
    s+=pa(e+' V900 H-20 Z','#E6D29B')+f'<g transform="translate(0 12)">{pa(e+" V900 H-20 Z","url(#bank)")}</g>'
    for i in range(46): x=R.uniform(0,W_); y=R.uniform(700,840); s+=pa(f'M{f(x-90)} {f(y)} Q{f(x)} {f(y-14)} {f(x+90)} {f(y)} Q{f(x)} {f(y+12)} {f(x-90)} {f(y)} Z','#B9D88C' if i%2 else '#9CC878',.7)
    for i,x in enumerate(range(70,6480,215)): s+=g(reeds(R.uniform(.42,.56)),x+R.uniform(-50,50),692+R.uniform(-3,6))
    for i in range(150):
        x,y=R.uniform(0,W_),R.uniform(706,856); s+=g(tuft(R.uniform(14,24)),x,y) if i%3 else g(flower(R.uniform(26,38),R.choice(('#F28A9B','#FFFFFF','#FFD66B','#B99CE4'))),x,y)
    # between the plots, at the middle of each gap: something slim that stands there
    mids=[W_*(.05+.09*i+.045) for i in range(10)]; kinds=[0,1,0,2,1,0,2,1,2,0]
    for x,k in zip([40]+mids+[6440],[1]+kinds+[2]):
        s+=el(x+6,858,74,11,'#7FAF63',0,.55)
        if k==0: s+=g(palm(158,1.0),x-6,858)+g(bush(76,'green','#F28A9B'),x+30,860)
        if k==1: s+=g(palm(156,.92),x+18,858)+g(palm(112,.74),x-34,860)+g(tuft(30),x+44,860)
        if k==2: s+=g(cypress(196),x-20,858)+g(cypress(146),x+30,860)+g(bush(60,'lime','#FFFFFF'),x+4,862)
    # the pavement: a kerb, then big soft stones with a star course
    s+=rr(0,858,W_,222,0,'#E9D3AC')+rr(0,858,W_,16,0,'#FBEBCB')+rr(0,874,W_,7,0,'#CDB083')
    for j,(y,h,w) in enumerate(((881,56,162),(984,96,216))):
        for i in range(int(W_/w)+2):
            x=i*w-(j*70); q=R.random(); s+=rr(x+3,y+3,w-6,h-5,9,('#EFDCB8','#E4CCA2','#EAD5AF')[int(q*3)])
    s+=rr(0,937,W_,47,0,'#D9BE91')
    for i in range(int(W_/54)+1): x=i*54+27; s+=(star8(x,960.5,17,'#6FAFAE')+ci(x,960.5,5.5,'#F6E7C6')) if i%2==0 else pa(f'M{x} {945.5} L{x+15} 960.5 L{x} 975.5 L{x-15} 960.5 Z','#D98A5E')
    s+=rr(0,937,W_,4,0,'#C2A474',.7)+rr(0,980,W_,4,0,'#C2A474',.7)
    return s
def plot(): # 500 x 220: a dug-out foundation with its first stones, a string round it and an empty sign
    s=el(250,196,236,20,'#8DB368',0,.55)
    b='M22 190 C30 150 84 132 150 128 H352 C420 132 470 152 480 190 Q466 210 420 210 H84 Q34 210 22 190 Z'
    s+=pa(b,'#D9B37C')+clip(b,pa('M0 100 H120 C90 150 80 190 90 230 H0 Z','#C49A62')+pa('M150 136 H352 C410 140 446 158 452 180 H60 C66 158 100 138 150 136 Z','#B98B55')+pa('M150 136 H190 C140 150 110 164 104 180 H60 C66 158 100 138 150 136 Z','#A57A48')+''.join(el(x,y,r,r*.6,'#C49A62') for x,y,r in ((120,200,7),(210,203,5),(300,199,8),(390,204,6),(440,196,5))))
    st=lambda x,y,w,h,c=('#E9DDC6','#CFBF9F'): rr(x,y,w,h,7,c[0])+rr(x,y,w*.28,h,7,c[1])+rr(x+w*.4,y+5,w*.42,5,2.5,'#FFFFFF',.5)
    for i,(x,w) in enumerate(((66,58),(128,46),(178,60),(242,50),(296,58),(358,46),(408,42))): s+=st(x,164,w,30,('#EADFCA','#D0C1A3') if i%2 else ('#DCCEB1','#C0AF8D'))
    s+=st(84,138,52,28)+st(140,140,44,26,('#DCCEB1','#C0AF8D'))+st(330,140,50,26)
    s+=''.join(rr(x-4,y-62,8,72,3,'#9A6A3A') for x,y in ((40,188),(214,150)))+ln('M40 134 Q130 112 214 96','#FFF6DC',3.5)+''.join(pa(f'M{x} {y} l16 -4 l-5 18 Z',c) for x,y,c in ((82,122,'#E0705A'),(124,113,'#F2C14B'),(166,104,'#5FA9A4')))
    s+=ln('M404 196 V66','#9A6A3A',13)+ln('M400 194 V72','#7D532B',4,.7)+rr(338,22,134,72,11,'#A56B3D')+rr(345,28,120,59,8,'#FFF3DA')+rr(345,28,26,59,8,'#EBD9B4')+''.join(ci(x,y,3.4,'#A56B3D') for x,y in ((353,36),(457,36),(353,79),(457,79)))
    # a trowel in a small heap of sand
    return s+pa('M250 140 Q276 104 302 140 Z','#EBCB90')+pa('M250 140 Q262 118 274 116 Q266 128 268 140 Z','#D5B075')+g(ln('M0 0 V-14','#7D8794',5)+rr(-5,-36,10,24,5,'#C9574A')+pa('M-11 0 H11 L0 26 Z','#A9B4C2'),286,112,1,18)
def scaffold(): # 520 x 600, see-through between the poles
    P_,PD,PL='#C08A50','#9A6A3A','#D9A868'
    s=''
    for x0,y0,x1,y1 in ((60,590,240,410),(460,400,280,220),(60,220,240,60)): s+=ln(f'M{x0} {y0} L{x1} {y1}',PD,10)
    for y in (404,216,48): s+=rr(26,y,468,20,6,P_)+rr(26,y+13,468,8,4,PD)+''.join(rr(x,y,4,20,0,PD,.7) for x in (120,226,330,430))+rr(300,y+3,150,5,2.5,PL,.8)
    for x in (52,176,344,468): s+=rr(x-9,16,18,576,7,P_)+rr(x-9,16,7,576,4,PD)+''.join(ln(f'M{x-13} {y+4} L{x+13} {y+16} M{x+13} {y+4} L{x-13} {y+16}','#F3E1B8',4.5) for y in (404,216,48))
    # a ladder, a bucket on a rope, a pile of bricks
    s+=''.join(ln(f'M{x} 592 L{x+22} 400',PL,9) for x in (236,284))+''.join(ln(f'M{238+(590-y)*.115} {y} H{284+(590-y)*.115}',PL,8) for y in range(430,585,30))
    s+=ln('M404 68 V292','#F3E1B8',4)+pa('M382 296 H426 L420 336 H388 Z','#5FA9A4')+pa('M382 296 H396 L398 336 H388 Z','#45868A')+ln('M384 296 Q404 262 424 296','#45868A',4)
    return s+''.join(rr(x,y,40,18,4,c) for x,y,c in ((90,386,'#D9775A'),(133,386,'#C4603F'),(111,366,'#D9775A'),(92,198,'#D9775A'),(135,198,'#C4603F')))
def boat(): # 320 x 200, sailing right; the hull sits on the picture's bottom edge
    return D('')+clip('M0 0 H320 V200 H0 Z',g(night.ship(),154,190,.83))+ln('M24 197 q18 -8 36 0 M250 197 q20 -8 40 0','#E4F5FD',5,.9)
def camel(): return g(night.camel(),136,256,1.33)
PIC=dict(city=(city,6480,1080),plot=(plot,500,220),scaffold=(scaffold,520,600),boat=(boat,320,200),camel=(camel,300,260))
