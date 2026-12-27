# The boy and girl explorers and the skeleton, in a 400 x 800 box. Two layers each: the skin in grey-white, which the apps tint,
# and over it the clothes, hair and features. Kept where the apps count on them: eyes (176,132) and (224,132), no bigger than the
# eyelid of 31 x 20 drawn over them; ears (120,144); the hand on the left (56,448); chest 288; tummy 400; head's top about 36.
from kit import *
S,SS,SDD='#FFFFFF','#E3DBD7','#CCC1BC' # the skin itself is white, so it takes the tone exactly, as the app's eyelids do
INK='#33231B'; HR,HD,HL='#4B3327','#372419','#6E4C39'
def shape(d,c,s=''): return pa(d,c)+clip(d,s)
HEAD='M200 50 C248 50 278 82 278 128 C278 178 244 214 200 214 C156 214 122 178 122 128 C122 82 152 50 200 50 Z'
def hand(d):
    x=200+d*145; a=S if d>0 else SS; k=SS if d>0 else SDD
    return el(x-d*17,436,7.5,15,a,d*24)+el(x,449,21,25,a,-d*7)+ln(f'M{x-6} 467 V457 M{x+6} 467 V457',k,2.6)
def skin(ears):
    s=''
    if ears: s+=''.join(el(200+d*79,143,15,20,S if d>0 else SS)+el(200+d*80,145,7.5,11,SS if d>0 else SDD) for d in (-1,1))
    s+=pa('M174 196 H226 V252 Q200 270 174 252 Z',SS)
    s+=shape(HEAD,S,pa('M90 40 H152 C126 84 126 178 166 222 H90 Z',SS,.55)+ln('M195 155 Q200 159 205 155',SDD,4))
    return s+hand(-1)+hand(1)
def face(inside=None): # inside: the headscarf's opening, which the cheeks stay in
    s=''.join(el(200+d*47,160,14,8.5,'#EE8A86',0,.5) for d in (-1,1)); s=clip(inside,s) if inside else s
    for d in (-1,1):
        x=200+d*24
        s+=el(x,132,13,10,'#FFFFFF',0,.42)+el(x,132,9.4,9.8,INK)+ci(x+3.2,128,3.5,'#FFFFFF')+ci(x-3,136,1.7,'#FFFFFF',.8)
        s+=ln(f'M{x-11.5} 140.5 Q{x} 149 {x+11.5} 140.5','#4A2C1E',2,.26) # just under the lid: the closed eye's line
        s+=ln(f'M{x-9} {108+(1.6 if d<0 else -.6)} Q{x} 101.5 {x+9} {108+(1.6 if d>0 else -.6)}','#3A2619',4.4)
    # a closed smile: the same face is used asleep in bed
    return s+ln('M185 174.5 Q200 186.5 215 174.5','#F0918A',6.5)+ln('M181 169.5 Q200 185 219 169.5','#7E312E',4.6)
def sleeve(d,c,cd,cl): # from the shoulder to the wrist, a little away from the body; a turned cuff
    col=c if d>0 else cd; X=lambda v:200+d*v
    s=pa(f'M{X(36)} 224 C{X(66)} 222 {X(84)} 238 {X(94)} 266 L{X(161)} 414 Q{X(146)} 432 {X(119)} 430 L{X(52)} 306 Z',col)
    if d>0: s+=pa(f'M{X(60)} 312 L{X(119)} 430 Q{X(126)} 431 {X(131)} 430 L{X(74)} 306 Z',cd,.55)
    return s+pa(f'M{X(155)} 400 Q{X(138)} 416 {X(111)} 414 L{X(119)} 433 Q{X(148)} 435 {X(165)} 418 Z',cl if d>0 else c)
def boy():
    A,D_,L_='#8FC6F2','#6CA6DC','#BFE0FA'; T,TD,TL='#5476B4','#40609A','#7391C8'
    s=''
    for x,d in ((168,-1),(232,1)): # trousers and shoes
        s+=shape(f'M{x-28} 600 H{x+28} L{x+25} 758 Q{x} 764 {x-25} 758 Z',T if d>0 else TD,pa(f'M{x-40} 600 H{x-11} L{x-13} 770 H{x-40} Z',TD if d>0 else '#365388')+pa(f'M{x-40} 742 Q{x} 750 {x+40} 742 V770 H{x-40} Z',TL if d>0 else T))
        s+=shape(f'M{x-29} 788 C{x-32} 766 {x-18} 752 {x} 752 C{x+18} 752 {x+32} 766 {x+29} 788 Z','#FFFFFF',pa(f'M{x-40} 740 H{x-10} Q{x-20} 768 {x-16} 800 H{x-40} Z','#DCE3EE')+pa(f'M{x-24} 772 Q{x} 762 {x+24} 772 L{x+34} 800 H{x-34} Z','#F27F6B'))+rr(x-31,785,62,13,6.5,'#F4EEDD')+ln(f'M{x-9} 763 H{x+9}','#A9B6CC',4)
    s+=sleeve(-1,A,D_,L_)+sleeve(1,A,D_,L_)
    b='M160 220 Q200 262 240 220 C268 222 282 236 284 266 C284 360 290 520 300 634 Q200 658 100 634 C110 520 116 360 116 266 C118 236 132 222 160 220 Z'
    s+=shape(b,A,pa('M80 200 H148 C150 360 140 520 132 660 H80 Z',D_)+pa('M80 612 Q200 636 320 612 V630 Q200 654 80 630 Z',L_)+pa('M80 612 L135 621 L134 639 L80 630 Z',A)+ln('M246 420 C250 500 254 560 258 616',D_,5,.55)+ln('M168 440 C166 510 162 570 160 622',D_,5,.55))
    s+=pa('M186 246 H214 V362 Q200 374 186 362 Z','#EAF5FE')+pa('M186 246 H193 V367 Q189 365 186 362 Z','#C9DFF2')+''.join(ci(200.5,y,4.4,'#5E93C8') for y in (274,304,334))
    s+=pa('M156 217 Q152 240 170 256 L198 246 Q176 238 166 216 Z',L_)+pa('M244 217 Q248 240 230 256 L202 246 Q224 238 234 216 Z','#FFFFFF')
    # hair at the sides and a small white kufi
    s+=pa('M121 138 C114 104 120 76 146 58 L160 84 C142 92 134 108 134 126 C130 130 126 134 121 138 Z',HD)+pa('M279 138 C286 104 280 76 254 58 L240 84 C258 92 266 108 266 126 C270 130 274 134 279 138 Z',HR)
    s+=pa('M136 104 C146 84 172 78 200 78 C228 78 254 84 264 104 C258 82 236 66 200 66 C164 66 142 82 136 104 Z',HR)
    k='M127 86 C124 50 156 31 200 31 C244 31 276 50 273 86 Q200 62 127 86 Z'
    s+=shape(k,'#FFFFFF',pa('M100 20 H166 C146 40 142 60 146 100 H100 Z','#DDE4EE')+''.join(star8(x,y,6.5,'#C9D3E4') for x,y in ((172,50),(202,45),(232,50),(256,60),(148,60))))+ln('M129 85 Q200 61 271 85','#E3E9F2',10)+ln('M132 84 Q200 61 268 84','#BFCADC',2.4)
    return s+face()
def girl():
    A,D_,L_='#B99CE4','#9A7ACD','#D5C1F2'; P_,PD,PL='#F7A8BB','#E4859F','#FBCBD6'
    s=''
    for x in (170,230): s+=shape(f'M{x-29} 790 C{x-32} 768 {x-18} 756 {x} 756 C{x+18} 756 {x+32} 768 {x+29} 790 Z','#E4859F',pa(f'M{x-40} 740 H{x-10} Q{x-20} 768 {x-16} 800 H{x-40} Z','#C96A86'))+rr(x-31,786,62,12,6,'#F4EEDD')
    s+=sleeve(-1,A,D_,L_)+sleeve(1,A,D_,L_)
    b='M160 222 Q200 250 240 222 C268 224 282 238 284 268 C286 380 304 600 324 762 Q200 788 76 762 C96 600 114 380 116 268 C118 238 132 224 160 222 Z'
    fl=lambda x,y,k=1: ''.join(ci(x+5.2*k*math.cos(a*1.2566),y+5.2*k*math.sin(a*1.2566),3.6*k,'#F3EAFD',.9) for a in range(5))+ci(x,y,2.8*k,'#FFD27A')
    s+=shape(b,A,pa('M50 200 H150 C152 420 134 620 122 800 H50 Z',D_)+ln('M182 470 C178 580 170 690 166 772 M238 460 C246 580 256 690 262 768',D_,6,.6)+ln('M284 480 C292 580 300 670 308 740',L_,5,.7)+pa('M40 716 Q200 744 360 716 V730 Q200 758 40 730 Z',L_)+pa('M40 716 L133 728 L131 743 L40 730 Z',A)+pa('M80 384 Q200 412 320 384 V402 Q200 432 80 402 Z',L_)+pa('M80 384 H149 L148 420 L80 402 Z',A)+''.join(fl(x,y) for x,y in ((206,446),(252,506),(178,560),(228,612),(284,640),(196,680),(140,640),(262,440),(148,470),(258,696))))
    # the hijab: soft pink, wrapped under the chin, one end over the shoulder
    h='M200 34 C260 34 296 72 294 134 C293 176 298 204 306 232 C318 270 306 296 286 316 Q246 348 204 350 Q148 346 112 314 C94 294 84 268 94 232 C102 204 107 176 106 134 C104 72 140 34 200 34 Z'
    face_='M200 68 C240 68 263 95 263 134 C263 178 236 208 200 208 C164 208 137 178 137 134 C137 95 160 68 200 68 Z'
    H=shape(h,P_,pa('M70 20 H166 C120 60 116 170 140 212 C124 250 126 300 152 352 H70 Z',PD)+pa('M262 170 C276 204 292 218 306 240 C276 292 200 312 116 296 L124 268 C186 278 240 250 262 170 Z',PL,.75)+ln('M150 246 C186 252 226 242 250 218 M236 50 C262 64 278 92 279 126',PL,5)+ln('M178 326 C226 328 268 306 296 270',PD,5,.8))
    # its opening, cut out so the tinted face shows through
    s+=f'<mask id="fm"><rect width="400" height="800" fill="#fff"/><path d="{face_}" fill="#000"/></mask><g mask="url(#fm)">{H}</g>'+ln(face_,PL,8)
    s+=clip(face_,pa('M120 50 H280 V106 C258 90 230 86 200 86 C170 86 142 90 120 106 Z','#E88BA4')+pa('M120 50 H166 C154 66 150 78 149 92 L120 106 Z',PD)+ln('M130 98 C150 88 172 85 200 85 C228 85 250 88 270 98',PL,3))
    return s+face(face_)
def skeleton(wave=False): # friendly and round, in the same box and pose
    B,BD,BL='#FBF6E6','#DDD3BC','#FFFFFF'; o=''
    def bone(x0,y0,x1,y1,w):
        a=math.atan2(y1-y0,x1-x0); nx,ny=-math.sin(a)*w*.42,math.cos(a)*w*.42; q=lambda c,dx: ln(f'M{f(x0+dx)} {f(y0)} L{f(x1+dx)} {f(y1)}',c,w)+''.join(ci(x+dx+k*nx,y+k*ny,w*.62,c) for x,y in ((x0,y0),(x1,y1)) for k in (-1,1))
        return q(BD,-3)+q(B,1.5)
    s=''
    for i in range(8): s+=rr(188,232+i*42,24,28,9,BD)+rr(191,232+i*42,21,25,8,B)      # the spine
    for i,(w,h) in enumerate(((64,24),(76,28),(80,28),(70,22))): # ribs
        y=262+i*38; s+=''.join(ln(f'M{200+d*12} {y} C{200+d*w*.8} {y-8} {200+d*w*1.15} {y+h*.6} {200+d*w*.55} {y+h+8}',c,11) for d in (-1,1) for c in ([B] if d>0 else [BD,]))
        s+=ln(f'M188 {y} C{200-w*.8} {y-8} {200-w*1.15} {y+h*.6} {200-w*.55} {y+h+8}',B,7)
    s+=bone(136,238,188,228,13)+bone(264,238,212,228,13)                       # collar bones
    s+=bone(128,254,98,334,17)+bone(94,352,64,424,15)
    s+=(bone(272,254,302,334,17)+bone(306,352,336,424,15)) if not wave else (bone(272,254,318,316,17)+bone(326,302,346,214,15))
    def palm_(x,y,up=1): return el(x,y,15,14,BD)+el(x+1.5,y-1,14,13,B)+''.join(ln(f'M{f(x+k*7.5)} {f(y+up*12)} L{f(x+k*10)} {f(y+up*(29-abs(k)*3))}',B if k>-1 else BD,7.5) for k in (-1,0,1))+ln(f'M{x+13} {y-2} l8 {up*9}',B,7)
    s+=palm_(56,446)+(palm_(344,446) if not wave else palm_(348,186,-1))
    s+=pa('M200 566 C170 548 130 552 128 582 C128 616 164 626 182 612 Q200 604 218 612 C236 626 272 616 272 582 C270 552 230 548 200 566 Z',BD)+pa('M203 566 C176 550 138 556 137 582 C137 610 168 618 184 606 Q202 597 220 606 C238 618 270 610 270 582 C268 554 230 550 203 566 Z',B)+el(168,584,12,10,BD)+el(234,584,12,10,BD)
    for x in (168,232): s+=bone(x,618,x,686,18)+bone(x,708,x,764,16)+el(x-1,697,14,10,BD)+el(x+1,696,12,9,B)+el(x+(4 if x>200 else -4),787,24,10,BD)+el(x+(5 if x>200 else -3),785,22,8.5,B)
    # the skull: big soft eyes and a smile
    sk='M200 48 C250 48 280 82 280 126 C280 156 268 172 250 180 V196 Q250 212 200 212 Q150 212 150 196 V180 C132 172 120 156 120 126 C120 82 150 48 200 48 Z'
    s+=shape(sk,B,pa('M90 40 H150 C126 84 128 160 164 220 H90 Z',BD,.75)+el(234,80,20,11,BL,24))
    s+=''.join(el(x,132,19,21,'#46557F')+ci(x+6,125,6,'#FFFFFF')+ci(x-5,140,3,'#FFFFFF',.7) for x in (172,228))+pa('M200 152 L193 164 Q200 168 207 164 Z','#8E8AA0')+ln('M176 181 Q200 199 224 181','#6C6F8E',5)
    return s
