# The Prophets' trail's 25 lands. Each is two layers, x -600..1920 (0..1920 is the stop; the rest shows as the child walks in):
# back = sky and far hills, front = the ground and what stands on it. The apps draw the track, signposts and walker over them.
import math,random,re
from base import *
import things as T, places as P, objects as O, sea, street
from things import TREE
from gates import lin,rad,glow,spark
X0,X1,H,TOP=-600,1920,1280,-200
TREE.update(olive=('#7C9660','#97AF76','#B4C793'),dry=('#8E9A52','#A7B26A','#C2CB8A'),night=('#3E5A78','#4E6E8C','#6485A2'),dusk=('#5E7F8C','#7497A0','#92B0B4'),warm=('#6E9A4C','#88B25E','#A8CB7E'))
def way(x): return 1080*(.6+.03*math.sin((x/1920-.14)/.72*2*math.pi)) # the middle of the track
def curve(y,parts,c,o=1,base=H): return pa(f'M{X0} {base} L'+' L'.join(f'{x} {f(y-sum(a*math.sin(x/n+p) for a,n,p in parts))}' for x in range(X0,X1+1,20))+f' V{base} Z',c,o)
_q=[0]
def grad(x,y,w,h,stops,o=1): _q[0]+=1; i=f'sg{_q[0]}'; return '<defs>'+lin(i,[(a,c,b) for a,c,b in stops])+f'</defs><rect x="{x}" y="{y}" width="{w}" height="{h}" fill="url(#{i})"/>'
def halo(x,y,r,c,o=1): _q[0]+=1; i=f'hl{_q[0]}'; return '<defs>'+rad(i,c,o)+'</defs>'+glow(i,x,y,r)
def TS(x): return '<!--S-->'+x.replace('<!--S-->','').replace('<!--/S-->','')+'<!--/S-->' # the still sky
def sky(a,b,c,at=.62): return TS(rr(X0,TOP,X1-X0,1-TOP,0,a)+grad(X0,0,X1-X0,640,[(0,a,1),(at,b,1),(1,c,1)]))
def sun(x=1630,y=196,c='#FFD45E',l='#FFE794',h='#FFF3C4'): return TS(halo(x,y,300,h,.95)+ci(x,y,66,c)+ci(x+8,y-8,50,l))
def moon(x=1640,y=200,r=58,h='#FFF3D0'): return TS(halo(x,y,250,h,.4)+crescent(x,y,r,'#F4E3B0','#FFF6DC'))
def stars(n,seed,y1=430,c='#FFF8E0',big=5):
    q=random.Random(seed); s=''
    for _ in range(n): x,y=q.uniform(X0,X1),q.uniform(20,y1); s+=ci(x,y,q.uniform(1.6,4),c,round(q.uniform(.5,1),2))
    while big:
        x,y=q.uniform(X0+60,X1-60),q.uniform(110,y1-60)
        if abs(x-1650)>170: s+=spark(x,y,q.uniform(10,17),c,.95); big-=1
    return TS(s)
def cl(x,y,k,c='#FFFFFF',d='#DCEBF5',o=.95): return (TS if y<310 else str)(g(pa('M-150 26 Q-168 -14 -116 -22 Q-104 -70 -48 -60 Q-14 -104 42 -72 Q96 -84 104 -34 Q160 -34 158 8 Q156 28 134 28 H-134 Z',c)+pa('M-150 26 Q-160 2 -138 -12 Q-120 14 -60 6 Q-10 22 40 6 Q100 16 157 0 Q158 28 134 28 H-134 Z',d),x,y,k).replace('<g ',f'<g opacity="{o}" ',1))
def birds(x,y,k,c='#5B6B7C'): return TS(''.join(ln(f'M{f(x+dx*k-17*k*q)} {f(y+dy*k-5*k*q)} Q{f(x+dx*k-7*k*q)} {f(y+dy*k-12*k*q)} {f(x+dx*k)} {f(y+dy*k)} Q{f(x+dx*k+7*k*q)} {f(y+dy*k-12*k*q)} {f(x+dx*k+17*k*q)} {f(y+dy*k-5*k*q)}',c,4*k*q) for dx,dy,q in ((0,0,1),(52,-22,.8),(-46,-28,.75),(98,6,.65),(20,-58,.6))))
def mts(L,c,d,l,y=600,snow=False,seed=3): # rounded far mountains: a lit side to the right, a few folds
    q=random.Random(seed); s=''
    for x,w,h in L:
        p=[(-.56,0),(-.4,.2),(-.27,.52),(-.17,.62),(-.06,.95),(.03,1),(.12,.86),(.22,.6),(.34,.44),(.45,.16),(.58,0)]
        p=[(a+q.uniform(-.015,.015),b+q.uniform(-.03,.03)*(b>.1)) for a,b in p]; P_=[(x+a*w,y-b*h) for a,b in p]
        d_=f'M{f(P_[0][0])} {f(y+60)} L{f(P_[0][0])} {f(P_[0][1])}'
        for i in range(1,len(P_)):
            a,b=P_[i-1],P_[i]; m=((a[0]+b[0])/2,(a[1]+b[1])/2); d_+=f' Q{f(a[0])} {f(a[1])} {f(m[0])} {f(m[1])}'
        d_+=f' L{f(P_[-1][0])} {f(P_[-1][1])} V{f(y+60)} Z'; t=P_[5]
        i_=pa(f'M{f(t[0])} {f(t[1]-30)} L{f(t[0]-w*.03)} {f(t[1]+h*.2)} L{f(t[0]+w*.035)} {f(t[1]+h*.42)} L{f(t[0]-w*.05)} {f(t[1]+h*.7)} L{f(t[0]+w*.03)} {f(y+60)} H{f(x+w)} V{f(t[1]-60)} Z',l)
        i_+=pa(f'M{f(x-w*.2)} {f(y-h*.5)} L{f(x-w*.23)} {f(y-h*.3)} L{f(x-w*.17)} {f(y-h*.14)} L{f(x-w*.24)} {f(y+60)} H{f(x-w)} V{f(y-h)} Z',d,.55)
        if snow: i_+=pa(f'M{f(x-w*.4)} {f(y-h*1.2)} H{f(x+w*.5)} L{f(x+w*.18)} {f(y-h*.62)} L{f(x+w*.11)} {f(y-h*.74)} L{f(x+w*.05)} {f(y-h*.6)} L{f(x-w*.01)} {f(y-h*.73)} L{f(x-w*.07)} {f(y-h*.6)} L{f(x-w*.12)} {f(y-h*.7)} L{f(x-w*.2)} {f(y-h*.62)} Z',snow if isinstance(snow,str) else '#FFFFFF',.95)
        s+=pa(d_,c)+clip(d_,i_)
    return s
def treeline(y,c,seed,n=60,lo=14,hi=34,x0=X0,x1=X1): q=random.Random(seed); return ''.join(el(x0+(x1-x0)*(i+q.random())/n,y,q.uniform(lo,hi)*1.15,q.uniform(lo,hi),c) for i in range(n))
def mist(y,h,c,o=.6): return grad(X0,y,X1-X0,h,[(0,c,0),(.7,c,o),(1,c,o)])
def sh(w,o=.13,c='#3A2A1C'): return el(0,2,w,max(6,w*.1),c,0,o)
def at(x,y,s,k=1,fl=False,w=0): return (y,'') if x<-235 else (y,(g(sh(w),x,y) if w else '')+g(s,x,y,k,0,fl))
def box(n,x,y,k,fl=False,D=None):
    if x<-235: return (y,'')
    s=(D or {**O.C,**P.C})[n]; return (y,g(g(s,-256,-474),x,y,k,0,fl)) # a trail picture, its foot at x,y
def stand(L): return ''.join(s for _,s in sorted(L,key=lambda t:t[0]))
def near(L): return L
def ground(c0,c1,c2,c3,seed,top=544): # the land from the horizon down: lighter far off, broad soft bands nearer
    q=random.Random(seed); s=curve(top,[(9,260,q.random()*6),(5,110,q.random()*6)],c0)
    s+=curve(690,[(13,300,q.random()*6),(6,130,q.random()*6)],c1)+curve(812,[(18,340,q.random()*6),(8,150,q.random()*6)],c2)+curve(940,[(20,280,q.random()*6),(8,120,q.random()*6)],c3)
    return s
NO=[] # places nothing may be scattered on: (x0,x1)
def spots(seed,n,fn,y0=700,y1=1050,gap=None,far=0): # scattered things, bigger as they come nearer; never on the track
    q=random.Random(seed); L=[]; tries=0
    while len(L)<n and tries<4000:
        tries+=1; x=q.uniform(X0+20,X1-20); y=q.uniform(560,600) if len(L)<far else q.uniform(y0,y1)
        if any(a<x<b for a,b in NO) or abs(y-way(x))<62 or any(abs(x-a)<(gap or 70) and abs(y-b)<34 for a,b,_ in L): continue
        k=.42+(y-560)/480*.75; L.append((x,y,fn(q,k)))
    return stand([(y,g(s,x,y)) for x,y,s in L])
def tufts(seed,c,d,n=30,far=7): return spots(seed,n,lambda q,k:T.tuft(q.uniform(34,50)*k,c,d),far=far)
def stones(seed,c,n=14,far=3): return spots(seed,n,lambda q,k:sh(26*k)+T.rock(q.uniform(34,66)*k,c),far=far)
def blooms(seed,cols,n=24,far=5): return spots(seed,n,lambda q,k:T.flower(q.uniform(34,46)*k,q.choice(cols)),far=far,gap=46)
def clump(q,k,cols): return ''.join(g(T.flower(h*k,q.choice(cols)),x*k,y*k) for x,y,h in ((-26,-4,40),(24,-6,42),(0,0,48),(-10,8,36),(34,8,34)))
def clumps(seed,cols,n=9): return spots(seed,n,lambda q,k:clump(q,k,cols),gap=150)
def corner(l=None,r=None): return (g(l,56,1090,1.25) if l else '')+(g(r,1866,1090,1.25) if r else '') # near things at the two bottom corners
def tree(h,c='green',fr=None): return sh(h*.3)+T.tree(h,c,fr)
def palm(h,k=None): return sh(h*.3)+palmk(h,k or h/190)
import kit
def palmk(h,k): return kit.palm(h,k)
def bush(w,c='green',d=None): return sh(w*.5)+T.bush(w,c,d)
def tentb(w,c='#C08A5A',d='#9C6A42',e='#F3DFBC'): return sh(w*.55)+T.tent(w,c,d,e)
def house(w,h,c=('#F0DDB8','#D8BE90','#FFF1D3'),lit=None,win=2,door='#2F8F8A',dome=False,seed=1): # a flat-roofed mud house, its foot in the middle
    a,b,l=c; wc=lit or '#8A6440'; s=sh(w*.56)
    if dome: s+=pa(f'M{f(-w*.24)} {f(-h)} A{f(w*.24)} {f(w*.22)} 0 0 1 {f(w*.24)} {f(-h)} Z',a)+pa(f'M{f(-w*.24)} {f(-h)} A{f(w*.24)} {f(w*.22)} 0 0 1 {f(-w*.02)} {f(-h-w*.22)} Q{f(-w*.14)} {f(-h-w*.12)} {f(-w*.12)} {f(-h)} Z',b)
    s+=rr(-w/2,-h,w,h,4,a)+rr(-w/2,-h,w*.26,h,4,b)+rr(-w/2-5,-h-9,w+10,15,5,l)+rr(-w/2-5,-h-9,w*.28,15,5,b)
    s+=''.join(rr(-w*.42+i*w*.2,-h+13,7,6,2,'#A97B4C') for i in range(5))
    dh=min(h*.46,62); dw=dh*.56; s+=pa(arch(-dw/2,-dh,dw,dh),lit or door)+(pa(arch(-dw/2,-dh,dw*.4,dh),'#000000',.14) if not lit else '')
    for i in range(win): x=(-.36,.24,.0)[i]*w; s+=pa(arch(x,-h*.8,w*.13,h*.24),wc)
    return s
def stall(w,c,goods): # a market stall under a striped awning
    s=sh(w*.56)+rr(-w*.44,-w*.72,w*.045,w*.72,3,'#8F5F36')+rr(w*.395,-w*.72,w*.045,w*.72,3,'#8F5F36')+rr(-w*.4,-w*.66,w*.8,w*.34,0,'#6E4526',.22)
    for i,col in enumerate(goods): x=-w*.3+i*w*.6/(len(goods)-1); s+=pa(f'M{f(x-w*.1)} {f(-w*.3)} Q{f(x)} {f(-w*.48)} {f(x+w*.1)} {f(-w*.3)} Z',col)
    s+=rr(-w*.48,-w*.31,w*.96,w*.31,5,'#B07A4A')+rr(-w*.48,-w*.31,w*.24,w*.31,5,'#94643F')+rr(-w*.5,-w*.34,w,w*.06,4,'#D0A06A')
    n=7
    for i in range(n): a,b=-w*.56+i*w*1.12/n,-w*.56+(i+1)*w*1.12/n; s+=pa(f'M{f(a*.86)} {f(-w*.88)} H{f(b*.86)} L{f(b)} {f(-w*.62)} Q{f((a+b)/2)} {f(-w*.54)} {f(a)} {f(-w*.62)} Z',c if i%2==0 else '#FFF3DC')
    return s+rr(-w*.5,-w*.91,w,w*.05,4,'#8F5F36')
def cypress(h): return sh(h*.12)+street.cypress(h)
def pine(h,c=('#3F7F5C','#559A70')): return sh(h*.24)+T.pine(h,c)
def sheep(k,fl=False): return g(g(animals.sheep(),-256,-470),0,0,k,0,fl)
import animals
def pillar(h,w=None,c=('#E9CFA0','#CFAE78','#F9E8C6')):
    w=w or h*.17; s=sh(w*1.1)+rr(-w/2,-h,w,h,3,c[0])+rr(-w/2,-h,w*.32,h,3,c[1])+rr(w*.12,-h,w*.12,h,0,c[2])
    return s+rr(-w*.8,-w*.3,w*1.6,w*.32,4,c[0])+rr(-w*.8,-w*.3,w*.5,w*.32,4,c[1])+pa(f'M{f(-w*.55)} {f(-h+w*.3)} L{f(-w*.85)} {f(-h-w*.1)} H{f(w*.85)} L{f(w*.55)} {f(-h+w*.3)} Z',c[2])+rr(-w*.92,-h-w*.3,w*1.84,w*.26,3,c[0])
def pyramid(x,w,h,c,l,y=560): return pa(f'M{x-w/2} {y} L{x} {y-h} L{x+w/2} {y} Z',c)+pa(f'M{x} {y-h} L{x+w/2} {y} H{f(x+w*.06)} Z',l)+''.join(ln(f'M{f(x+w*.05*(i+1)/6)} {f(y-h+h*(i+1)/6)} H{f(x+w/2*(i+1)/6-4)}',c,2.4,.5) for i in range(5))
def wheat(h,c='#E0B040',d='#C08E28'): return ''.join(ln(f'M{x} 0 Q{f(x+b*.3)} {f(-h*.5)} {f(x+b)} {f(-h*k)}',d,h*.05)+el(x+b*1.1,-h*k-h*.06,h*.055,h*.17,c,b*1.4) for x,b,k in ((-h*.26,-h*.14,.74),(-h*.1,-h*.04,.94),(h*.06,h*.05,1),(h*.22,h*.14,.8)))
def write(n,back,front): # tablets see a little above and below the 1080: the sky goes up to TOP, the ground down to H
    sk=''.join(re.findall(r'<!--S-->(.*?)<!--/S-->',back,re.S)); far=re.sub(r'<!--S-->.*?<!--/S-->','',back,flags=re.S); front=re.sub(r'<!--/?S-->','',front)
    for nm,s in ((n+'_sky',sk),(n+'_far',far),(n+'_front',front)): open(f'svg/{nm}.svg','w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{X0} {TOP} {X1-X0} {H-TOP}" width="{X1-X0}" height="{H-TOP}">{s}</svg>')
