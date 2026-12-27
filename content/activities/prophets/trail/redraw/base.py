# shared by the memory cards: the tile, and pictures already drawn for other activities (use)
import re,math,random
from kit import *
from gates import spark,heart,fstar,lamp,kaaba,beads,mat
from buildings import dome,fin,GOLD
import people
shape=people.shape
_u=[0]
def use(p,x=0,y=0,k=1,rot=0,flip=False): # a 512 x 512 drawing from lib/, its middle put at x,y
    s=open(f'lib/{p}.svg').read(); vb=re.search(r'viewBox="([^"]+)"',s).group(1).split(); W,H=float(vb[2]),float(vb[3]); s=s[s.index('>',s.index('<svg'))+1:s.rindex('</svg>')]; _u[0]+=1; q=f'u{_u[0]}_'
    s=re.sub(r'\bid="',f'id="{q}',s); s=re.sub(r'url\(#',f'url(#{q}',s); s=re.sub(r'href="#',f'href="#{q}',s)
    K=512/max(W,H)*k
    return f'<g transform="translate({f(x)} {f(y)}) rotate({rot}) scale({-K if flip else K} {K}) translate({-W/2} {-H/2})">{s}</g>'
R0='M80 0 H432 A80 80 0 0 1 512 80 V432 A80 80 0 0 1 432 512 H80 A80 80 0 0 1 0 432 V80 A80 80 0 0 1 80 0 Z'
def tile(s,bg,disc,ground=None,extra='',sparks=True): # ground: (light,dark), two soft bands along the bottom
    o=pa(R0,bg)+ci(256,250,208,disc)
    if ground: o+=pa('M0 404 Q128 378 256 392 T512 388 V512 H0 Z',ground[0])+pa('M0 456 Q128 436 256 450 T512 444 V512 H0 Z',ground[1])
    if sparks: o+=''.join(spark(x,y,13*q,'#FFFFFF',.9) for x,y,q in ((62,84,1.3),(450,76,1),(468,184,.7),(44,206,.7)))
    return clip(R0,o+extra+s)
def sh(w=150,x=256,y=440,o=.13): return el(x,y,w,15,'#000000',0,o)
def crescent(x,y,r,c='#E9B949',l='#F7D67C'): # opens to the upper right
    d=f'M{f(x+r*.62)} {f(y+r*.68)} A{f(r)} {f(r)} 0 1 1 {f(x+r*.1)} {f(y-r)} A{f(r*.8)} {f(r*.8)} 0 1 0 {f(x+r*.62)} {f(y+r*.68)} Z'
    return pa(d,c)+clip(d,ci(x+r*.3,y-r*.1,r*1.02,l,.75))
SKY=('#CFE6F6','#E6F3FB'); SAND=('#F6E3BD','#FDF1D8'); GR=('#F0DCAE','#E3C88E'); GRASS=('#A8D48C','#8FC274'); FLOOR=('#E9CFA0','#DDBB84'); CARPET=('#C9675B','#B4524A')
def qlantern(h): # a hanging brass lantern, its ring at 0,0
    w=h*.62
    s=ln(f'M0 0 V{f(h*.12)}','#B98530',h*.04)+ci(0,h*.08,h*.05,'#D9A33F')
    s+=pa(f'M{f(-w*.36)} {f(h*.3)} Q{f(-w*.3)} {f(h*.14)} 0 {f(h*.1)} Q{f(w*.3)} {f(h*.14)} {f(w*.36)} {f(h*.3)} Z','#D9A33F')+pa(f'M0 {f(h*.1)} Q{f(w*.3)} {f(h*.14)} {f(w*.36)} {f(h*.3)} H{f(w*.06)} Z','#F2C75C')
    s+=pa(f'M{f(-w*.42)} {f(h*.3)} H{f(w*.42)} L{f(w*.5)} {f(h*.52)} L{f(w*.3)} {f(h*.84)} H{f(-w*.3)} L{f(-w*.5)} {f(h*.52)} Z','#D9A33F')
    for a,b in ((-.42,-.16),(-.12,.12),(.16,.42)): s+=pa(f'M{f(a*w*.92)} {f(h*.34)} H{f(b*w*.92)} L{f(b*w*1.06)} {f(h*.52)} L{f(b*w*.66)} {f(h*.8)} H{f(a*w*.66)} L{f(a*w*1.06)} {f(h*.52)} Z','#FFE9A6' if a!=-.12 else '#FFF6D2')
    return s+el(0,h*.6,w*.07,h*.09,'#FFB83D')+rr(-w*.34,h*.82,w*.68,h*.07,h*.02,'#F2C75C')+pa(f'M{f(-w*.16)} {f(h*.89)} H{f(w*.16)} L0 {f(h)} Z','#D9A33F')
