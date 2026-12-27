from things import *
# ---- things under the sea and on the coast, foot at 0,0, h or w in px ----
def branch(h,c,l): # branching coral
    s=''
    for d,w in ((f'M0 0 C{f(-h*.02)} {f(-h*.3)} {f(h*.03)} {f(-h*.6)} 0 {f(-h*.94)}',.14),(f'M0 {f(-h*.2)} C{f(-h*.2)} {f(-h*.26)} {f(-h*.3)} {f(-h*.4)} {f(-h*.3)} {f(-h*.72)}',.12),(f'M0 {f(-h*.3)} C{f(h*.2)} {f(-h*.34)} {f(h*.3)} {f(-h*.5)} {f(h*.28)} {f(-h*.8)}',.12),(f'M{f(-h*.24)} {f(-h*.4)} C{f(-h*.4)} {f(-h*.42)} {f(-h*.46)} {f(-h*.48)} {f(-h*.46)} {f(-h*.58)}',.1),(f'M{f(h*.25)} {f(-h*.46)} C{f(h*.4)} {f(-h*.46)} {f(h*.45)} {f(-h*.52)} {f(h*.45)} {f(-h*.62)}',.1)): s+=ln(d,c,h*w)
    for x,y in ((0,-.94),(-.3,-.72),(.28,-.8),(-.46,-.58),(.45,-.62)): s+=ci(x*h+h*.012,y*h-h*.005,h*.036,l)
    return s
def fan(h,c,d): # a sea fan
    P=f'M{f(-h*.05)} {f(-h*.12)} C{f(-h*.6)} {f(-h*.2)} {f(-h*.62)} {f(-h*.86)} {f(-h*.2)} {f(-h*.94)} C{f(-h*.08)} {f(-h*1.02)} {f(h*.12)} {f(-h*1.04)} {f(h*.24)} {f(-h*.92)} C{f(h*.62)} {f(-h*.8)} {f(h*.56)} {f(-h*.2)} {f(h*.05)} {f(-h*.12)} Z'
    r=''.join(ln(f'M0 {f(-h*.08)} Q{f(math.sin(a)*h*.3)} {f(-h*.12-math.cos(a)*h*.4)} {f(math.sin(a*1.15)*h*.78)} {f(-h*.1-math.cos(a)*h*.86)}',d,h*.026) for a in (-1.05,-.7,-.35,0,.35,.7,1.05))
    r+=''.join(f'<path d="M{f(-h*q)} {f(-h*(.18+q*.5))} A{f(h*q)} {f(h*q)} 0 0 1 {f(h*q)} {f(-h*(.18+q*.5))}" fill="none" stroke="{d}" stroke-width="{f(h*.018)}"/>' for q in (.2,.34,.48))
    return ln(f'M0 0 V{f(-h*.2)}',d,h*.09)+pa(P,c)+clip(P,r)
def tubes(h,c,d,hole): # tube sponges
    s=''
    for x,k,w in ((-.24,.62,.2),(.26,.72,.2),(0,1,.24),(.12,.42,.18)):
        s+=pa(f'M{f((x*.6-w*.36)*h)} 0 L{f((x-w*.5)*h)} {f(-h*k)} H{f((x+w*.5)*h)} L{f((x*.6+w*.36)*h)} 0 Z',c)+pa(f'M{f((x*.6-w*.36)*h)} 0 L{f((x-w*.5)*h)} {f(-h*k)} H{f((x-w*.2)*h)} L{f((x*.6-w*.14)*h)} 0 Z',d)+el(x*h,-h*k,w*.5*h,w*.2*h,c)+el(x*h,-h*k,w*.34*h,w*.12*h,hole)
    return s
def brain(w,c,d): # a round brain coral
    P=f'M{f(-w*.5)} 0 C{f(-w*.54)} {f(-w*.46)} {f(-w*.24)} {f(-w*.62)} 0 {f(-w*.62)} C{f(w*.26)} {f(-w*.62)} {f(w*.54)} {f(-w*.44)} {f(w*.5)} 0 Z'
    m=''.join(ln(f'M{f(-w*.44)} {f(-w*y)} q{f(w*.08)} {f(-w*.09)} {f(w*.16)} 0 t{f(w*.16)} 0 t{f(w*.16)} 0 t{f(w*.16)} 0 t{f(w*.16)} 0',d,w*.035) for y in (.1,.24,.38,.52))
    return pa(P,c)+clip(P,m+pa(f'M{f(-w*.6)} 0 V{f(-w*.7)} H{f(-w*.24)} Q{f(-w*.44)} {f(-w*.3)} {f(-w*.3)} 0 Z',d,.55))
def table(w,c,d): return pa(f'M{f(-w*.1)} 0 L{f(-w*.05)} {f(-w*.3)} H{f(w*.06)} L{f(w*.12)} 0 Z',d)+pa(f'M{f(-w*.5)} {f(-w*.34)} Q0 {f(-w*.14)} {f(w*.5)} {f(-w*.36)} Q{f(w*.46)} {f(-w*.46)} {f(w*.3)} {f(-w*.44)} Q0 {f(-w*.52)} {f(-w*.34)} {f(-w*.44)} Q{f(-w*.48)} {f(-w*.44)} {f(-w*.5)} {f(-w*.34)} Z',c)+''.join(el(x*w,y*w,w*.03,w*.02,d) for x,y in ((-.3,-.38),(-.14,-.42),(.04,-.4),(.2,-.42),(.34,-.38),(-.05,-.34),(.14,-.34)))
def anem(w,c,l): return ''.join(ln(f'M{f(i*w*.05)} {f(-w*.1)} Q{f(i*w*.12)} {f(-w*.34)} {f(i*w*.1+math.sin(i*2.1)*w*.05)} {f(-w*(.62-abs(i)*.05))}',c if i%2 else l,w*.09) for i in (-4,4,-3,3,-2,2,-1,1,0))+pa(f'M{f(-w*.3)} {f(-w*.16)} Q0 {f(-w*.06)} {f(w*.3)} {f(-w*.16)} L{f(w*.2)} 0 H{f(-w*.2)} Z',c)
def kelp(h,c,d,b=1):
    s=ln(f'M0 0 C{f(-h*.1*b)} {f(-h*.3)} {f(h*.12*b)} {f(-h*.62)} 0 {f(-h*.97)}',d,h*.028)
    for i in range(1,8):
        t=i/8; x=3*(1-t)**2*t*(-h*.1*b)+3*(1-t)*t*t*h*.12*b; y=-(3*(1-t)**2*t*.3+3*(1-t)*t*t*.62+t**3*.97)*h
        s+=leafp(h*(.24-.012*i),h*.045,c if i%2 else d,(58 if i%2 else -58),x,y)
    return s+leafp(h*.16,h*.04,c,6,0,-h*.93)
def grass(h,c,d): return ''.join(f'<path d="M{f(x*h-h*.035)} 0 Q{f((x+b*.4)*h)} {f(-h*k*.55)} {f((x+b)*h)} {f(-h*k)} Q{f((x+b*.5)*h+h*.06)} {f(-h*k*.45)} {f(x*h+h*.035)} 0 Z" fill="{q}"/>' for x,b,k,q in ((-.16,-.2,.62,d),(.16,.22,.7,d),(-.08,.06,.84,d),(.07,-.05,1,c),(-.02,-.16,.74,c),(.12,.12,.56,c)))
def star(r,c,l,rot=0):
    p=[]
    for i in range(10):
        q=r if i%2==0 else r*.46; a=i*math.pi/5-math.pi/2; p.append((q*math.cos(a),q*math.sin(a)))
    return g(f'<path d="M'+' L'.join(f'{f(x)} {f(y)}' for x,y in p)+f' Z" fill="{c}" stroke="{c}" stroke-width="{f(r*.22)}" stroke-linejoin="round"/>'+''.join(ci(r*k*math.cos(i*math.pi/2.5-math.pi/2),r*k*math.sin(i*math.pi/2.5-math.pi/2),r*.07,l) for i in range(5) for k in (.36,.68))+ci(0,0,r*.09,l),0,0,1,rot)
def scallop(w,c,d): 
    P=f'M{f(-w*.12)} 0 Q{f(-w*.56)} {f(-w*.2)} {f(-w*.46)} {f(-w*.5)} Q{f(-w*.24)} {f(-w*.84)} 0 {f(-w*.84)} Q{f(w*.24)} {f(-w*.84)} {f(w*.46)} {f(-w*.5)} Q{f(w*.56)} {f(-w*.2)} {f(w*.12)} 0 Z'
    return pa(P,c)+clip(P,''.join(ln(f'M0 0 L{f(math.sin(a)*w)} {f(-math.cos(a)*w)}',d,w*.045) for a in (-.85,-.5,-.17,.17,.5,.85)))+rr(-w*.18,-w*.1,w*.36,w*.12,w*.05,d)
def pebbles(w,c=('#B9A078','#CDB68E','#DCC9A4')): return el(-w*.3,-w*.08,w*.2,w*.12,c[0])+el(w*.08,-w*.12,w*.26,w*.16,c[1])+el(w*.12,-w*.17,w*.14,w*.07,c[2])+el(w*.42,-w*.05,w*.13,w*.08,c[0])
def shoal(k,c,o,n=7,seed=1,flip=False): # far-off fish, only a tint
    q=random.Random(seed); s=''
    for i in range(n):
        x,y,z=(i%4)*52-90+q.uniform(-12,12),(i//4)*40-20+q.uniform(-14,14)+(i%2)*10,q.uniform(.8,1.15); s+=g(pa('M-22 0 L-36 -10 L-33 10 Z',c)+el(0,0,25,12,c),x,y,z)
    return f'<g opacity="{o}">{g(s,0,0,k,0,flip)}</g>'
def gull(w,c='#FFFFFF',d='#C3D2DE'): return pa(f'M0 0 Q{f(-w*.16)} {f(-w*.24)} {f(-w*.5)} {f(-w*.2)} Q{f(-w*.24)} {f(-w*.1)} {f(-w*.07)} {f(w*.05)} Q0 {f(w*.09)} {f(w*.08)} {f(w*.05)} Q{f(w*.24)} {f(-w*.12)} {f(w*.5)} {f(-w*.24)} Q{f(w*.16)} {f(-w*.24)} 0 0 Z',c)+pa(f'M{f(-w*.5)} {f(-w*.2)} Q{f(-w*.38)} {f(-w*.23)} {f(-w*.33)} {f(-w*.2)} L{f(-w*.36)} {f(-w*.155)} Z M{f(w*.5)} {f(-w*.24)} Q{f(w*.38)} {f(-w*.26)} {f(w*.33)} {f(-w*.22)} L{f(w*.36)} {f(-w*.17)} Z',d)
def hut(w,wall='#FFF3DC',wd='#EAD7B2',roof='#D98B62'): return rr(-w*.5,-w*.5,w,w*.5,5,wall)+rr(-w*.5,-w*.5,w*.2,w*.5,5,wd)+pa(f'M{f(-w*.58)} {f(-w*.48)} L{f(-w*.4)} {f(-w*.76)} H{f(w*.4)} L{f(w*.58)} {f(-w*.48)} Z',roof)+pa(arch(-w*.02,-w*.34,w*.18,w*.34),'#A9764C')+pa(arch(w*.24,-w*.34,w*.13,w*.16),'#8FC4DE')+pa(arch(-w*.25,-w*.34,w*.13,w*.16),'#8FC4DE')
def stack(w,h,c,d,t,grass_=True,seed=1): # a sea cliff: rounded blocks, bands of rock, grass on the top
    q=random.Random(seed); a,b,e=q.uniform(.78,.9),1,q.uniform(.66,.84)
    P=f'M{f(-w*.5)} 0 C{f(-w*.5)} {f(-h*.3)} {f(-w*.47)} {f(-h*.5)} {f(-w*.43)} {f(-h*a+h*.08)} Q{f(-w*.41)} {f(-h*a)} {f(-w*.34)} {f(-h*a)} L{f(-w*.24)} {f(-h*a)} Q{f(-w*.2)} {f(-h*b)} {f(-w*.12)} {f(-h*b)} H{f(w*.14)} Q{f(w*.21)} {f(-h*b)} {f(w*.23)} {f(-h*b+h*.07)} L{f(w*.27)} {f(-h*e)} L{f(w*.36)} {f(-h*e)} Q{f(w*.42)} {f(-h*e)} {f(w*.44)} {f(-h*e+h*.08)} C{f(w*.48)} {f(-h*.4)} {f(w*.5)} {f(-h*.2)} {f(w*.5)} 0 Z'
    s=pa(P,c)+clip(P,pa(f'M{f(-w*.5)} 0 V{f(-h)} H{f(-w*.2)} L{f(-w*.24)} {f(-h*.6)} L{f(-w*.14)} {f(-h*.46)} L{f(-w*.2)} 0 Z',d)+''.join(ln(f'M{f(-w*.6)} {f(-h*y)} C{f(-w*.2)} {f(-h*y-h*.05)} {f(w*.1)} {f(-h*y+h*.05)} {f(w*.6)} {f(-h*y-h*.01)}',t,h*.028,.7) for y in (.2,.4,.6))+''.join(rr(x*w,-h*y,w*.09,h*.05,h*.02,t,.6) for x,y in ((.06,.52),(.24,.32),(-.02,.13),(.3,.1),(.02,.74))))
    if grass_:
        G,g2='#9FCB8B','#B2D8A0'
        s+=pa(f'M{f(-w*.26)} {f(-h*b+h*.09)} Q{f(-w*.22)} {f(-h*b-h*.04)} {f(-w*.12)} {f(-h*b-h*.035)} H{f(w*.14)} Q{f(w*.23)} {f(-h*b-h*.03)} {f(w*.24)} {f(-h*b+h*.08)} Q{f(w*.18)} {f(-h*b+h*.03)} {f(w*.12)} {f(-h*b+h*.08)} Q{f(w*.05)} {f(-h*b+h*.03)} {f(-w*.02)} {f(-h*b+h*.09)} Q{f(-w*.09)} {f(-h*b+h*.03)} {f(-w*.15)} {f(-h*b+h*.08)} Q{f(-w*.21)} {f(-h*b+h*.05)} {f(-w*.26)} {f(-h*b+h*.09)} Z',G)
        s+=pa(f'M{f(-w*.46)} {f(-h*a+h*.1)} Q{f(-w*.43)} {f(-h*a-h*.03)} {f(-w*.34)} {f(-h*a-h*.03)} H{f(-w*.24)} L{f(-w*.25)} {f(-h*a+h*.05)} Q{f(-w*.32)} {f(-h*a+h*.02)} {f(-w*.37)} {f(-h*a+h*.07)} Z',G)+pa(f'M{f(w*.26)} {f(-h*e-h*.02)} H{f(w*.36)} Q{f(w*.44)} {f(-h*e-h*.02)} {f(w*.46)} {f(-h*e+h*.1)} Q{f(w*.4)} {f(-h*e+h*.03)} {f(w*.35)} {f(-h*e+h*.07)} Q{f(w*.31)} {f(-h*e+h*.02)} {f(w*.265)} {f(-h*e+h*.05)} Z',g2)
    return s
