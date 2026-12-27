# Gates of Jannah, second look (all 38 pictures): a sunrise garden, and pearl doors with one big jewel picture across both halves
from gates import *
from signs import cl
P1,P2,P3='#FFF7E6','#F0E0BE','#FFFDF6'
JW=dict(salah=('#2F6FB5','#235793','#5FA0DE'),rayyan=('#1E9A93','#14777A','#58C6BB'),sadaqah=('#D9576B','#B53F56','#F08D97'),jihad=('#7458C2','#593FA3','#A48CE4'),hajj=('#96603A','#754726','#C49268'),kazimin=('#C4529A','#A03A7C','#E68CC4'),ayman=('#E39A22','#BF7A12','#F8C766'),dhikr=('#3F9A52','#2B7B3E','#7CC587'),quiz=('#4557C6','#3141A0','#8291EC'))
def cypress(h,c=('#3E8A63','#2F7053','#5BA97A')):
    w=h*.15
    s=rr(-h*.018,-h*.1,h*.036,h*.1,2,'#8A5F3E')+pa(f'M0 {f(-h)} C{f(w*.5)} {f(-h*.8)} {f(w*1.15)} {f(-h*.45)} {f(w*.9)} {f(-h*.18)} Q{f(w*.6)} {f(-h*.05)} 0 {f(-h*.05)} Q{f(-w*.6)} {f(-h*.05)} {f(-w*.9)} {f(-h*.18)} C{f(-w*1.15)} {f(-h*.45)} {f(-w*.5)} {f(-h*.8)} 0 {f(-h)} Z',c[0])
    s+=pa(f'M0 {f(-h)} C{f(-w*.5)} {f(-h*.8)} {f(-w*1.15)} {f(-h*.45)} {f(-w*.9)} {f(-h*.18)} Q{f(-w*.6)} {f(-h*.05)} 0 {f(-h*.05)} C{f(-w*.5)} {f(-h*.3)} {f(-w*.4)} {f(-h*.7)} 0 {f(-h)} Z',c[1])
    return s+''.join(leafp(h*.13,h*.022,c[2],12,w*a,-h*b) for a,b in ((.3,.62),(.5,.42),(.25,.3),(.6,.2)))
def rose(r,c=('#F2879B','#DE647F','#FBB9C5')): return ci(0,0,r,c[1])+ci(r*.06,-r*.08,r*.86,c[0])+ln(f'M{f(-r*.4)} {f(r*.1)} A{f(r*.42)} {f(r*.42)} 0 1 1 {f(r*.3)} {f(r*.3)} M{f(-r*.12)} {f(r*.02)} A{f(r*.16)} {f(r*.16)} 0 1 1 {f(r*.12)} {f(r*.1)}',c[2],r*.17)
def path2():
    W,H=3900,900; q=random.Random(11); C=('#FFFFFF','#FAD9CF','#FFF1EA')
    s='<defs>'+lin('sky',[(0,'#8CC6EE',1),(.42,'#C9E2F3',1),(.72,'#FFE9CF',1),(1,'#FFD3B4',1)])+rad('sun','#FFF3C8',1,.5)+lin('riv',[(0,'#FFE9CB',1),(.35,'#A5DEE6',1),(1,'#4FB4D0',1)])+lin('pathg',[(0,'#FFFDF4',1),(1,'#F6E6C6',1)])+lin('fallg',[(0,'#FFFFFF',1),(1,'#BFE9F2',1)])+lin('mist',[(0,'#FFF3DE',0),(1,'#FFF3DE',.9)])+rad('pg','#FFF0B8',.95)+''.join(f'<radialGradient id="ry{X}" gradientUnits="userSpaceOnUse" cx="{X}" cy="470" r="800"><stop offset="0" stop-color="#FFF6DC" stop-opacity=".5"/><stop offset=".45" stop-color="#FFF6DC" stop-opacity=".32"/><stop offset="1" stop-color="#FFF6DC" stop-opacity="0"/></radialGradient>' for X in (750,2300,3081))+'</defs>'+f'<rect width="{W}" height="620" fill="url(#sky)"/>'
    for X in (750,2300,3081):  # light fanning up from behind the hills
        s+=''.join(f'<path d="M{X} 470 L{f(X+800*math.cos(a-.045))} {f(470-800*math.sin(a-.045))} L{f(X+800*math.cos(a+.045))} {f(470-800*math.sin(a+.045))} Z" fill="url(#ry{X})"/>' for a in [.35+i*.243 for i in range(11)])+glow('sun',X,440,430)
    for x,y,k in ((120,70,.62),(560,120,.42),(1000,64,.6),(1500,120,.48),(1880,60,.62),(2620,96,.6),(3260,60,.56),(3640,130,.66)): s+=g(cl(*C),x,y,k)
    for i in range(26): s+=spark(q.uniform(40,W-40),q.uniform(24,230),q.uniform(6,12),'#FFFFFF',.9)
    # far peaks, lilac in the light, with long waterfalls
    A=lambda x:392-64*math.sin(2*math.pi*3*x/W+.9)-30*math.sin(2*math.pi*7*x/W+2)
    s+=curve2(W,H,392,((64,3,.9),(30,7,2)),'#CFC6E8')+curve2(W,H,452,((40,4,2.6),(18,9,.2)),'#B4C9DA')+f'<rect y="330" width="{W}" height="190" fill="url(#mist)"/>'
    for x,w in ((1090,26),(2968,50),(3190,40)):
        y=A(x)+22; s+=pa(f'M{x-w*.5} {f(y+6)} Q{x} {f(y-10)} {x+w*.5} {f(y+6)} L{x+w} 600 H{x-w} Z','url(#fallg)')+ln(f'M{x-w*.12} {f(y+26)} L{x-w*.3} 588 M{x+w*.2} {f(y+44)} L{x+w*.42} 588','#A9DDEB',w*.12)+el(x,592,w*1.7,16,'#FFFFFF',0,.85)
    s+=curve2(W,H,528,((30,3,2.1),(12,8,.4)),'#A9D6A6')
    for i,x in enumerate(range(40,W,96)):
        x+=q.uniform(-20,20); y=528-30*math.sin(2*math.pi*3*x/W+2.1)-12*math.sin(2*math.pi*8*x/W+.4); s+=g([cypress(120,('#7DBB97','#6BAA88','#93CBA8')),tree(96,'pale'),bush(74,'sage'),tree(112,'sage'),cypress(96,('#7DBB97','#6BAA88','#93CBA8'))][i%5],x,y+12)
    # the river, wide and full of light, with lily pads
    s+=curve2(W,H,572,((8,4,.3),),'#C9E8A8')+curve2(W,H,586,((7,4,.3),(3,9,1)),'url(#riv)')
    for i,x in enumerate(range(50,W,118)): s+=ln(f'M{x} {608+(i%3)*17} q16 -8 34 0 t34 0','#FFFFFF',5,.9)
    for i,x in enumerate((130,1080,2700,2890,3240,3480,3700)): s+=el(x,650,30,8,'#6DBB74')+el(x+38,656,20,6,'#8ACB82')+g(flower(26,('#F9BFCD','#FFFFFF')[i%2]),x+2,652)
    s+=curve2(W,H,674,((11,4,1.3),(5,9,0)),'#8FCB78')+curve2(W,H,700,((7,5,.2),),'#7DBE6A')
    # between the doors: tall cypresses and blossom, their tops in the gaps
    for k,x in enumerate([a+171.6 for a in DOORS[:-1]]):
        s+=(g(tree(430,'blossom','#FFF3F5'),x,716) if k%2 else g(tree(400,'lime','#F58F4E'),x,716))+g(cypress(505 if k%2==0 else 470),x+(0 if k%2==0 else 2),722)
    for x,h,c,fr in ((60,400,'blossom','#FFF3F5'),(2800,390,'green','#F58F4E'),(3352,400,'blossom','#FFF3F5'),(3836,410,'lime','#EF6B6B')): s+=el(x,712,100,13,'#64A857',0,.7)+g(tree(h,c,fr),x,712)
    for x,h in ((2716,330),(2888,280),(3264,300),(3448,340),(3726,330)): s+=g(cypress(h),x,716)
    for i,x in enumerate(range(16,W,84)): # rose hedges
        s+=g(bush(96,'green'),x,742)+''.join(g(rose(r,((('#F2879B','#DE647F','#FBB9C5'),('#FFF3EA','#F3D9C6','#F7C9B6'),('#F9B25E','#E8953A','#FFD69B'))[(i+j)%3])),x+a,b) for j,(a,b,r) in enumerate(((-24,714,10),(4,702,11),(27,718,9))))
    # a pale stone path with gold edges and star tiles
    s+=f'<ellipse cx="{W/2}" cy="776" rx="{W*.75}" ry="92" fill="url(#pg)"/>'+rr(-60,738,W+120,82,0,'#D9A33F')+rr(-60,738,W+120,72,0,'#F2C75C')+f'<rect x="-60" y="744" width="{W+120}" height="62" fill="url(#pathg)"/>'
    for i in range(46): x=W/45*i; s+=star8(x,775,20,'#F6D58A',.8)+star8(x,775,10,'#FFFDF4')+''.join(star8(x+43,775+d,7,'#EBCF94',.8) for d in(-14,14))
    # the front border: roses, tulips and daisies in deep grass
    s+=curve2(W,H,838,((6,9,.5),(4,17,0)),'#6DB463')+curve2(W,H,868,((5,11,1.4),),'#5AA257')
    fl=[lambda:flower(80,'#FFFFFF','#F7C04A'),lambda:tulip(82,'#F28AA6','#D96685'),lambda:flower(70,'#B98AE6'),lambda:tulip(76,'#F9B25E','#E8953A'),lambda:flower(76,'#F0788C')]
    for i,x in enumerate(range(18,W,50)): s+=g(tuft(q.uniform(30,44),'#7CC36C','#4B924D'),x+22,896)+g(fl[(i*3+i//5)%5](),x+q.uniform(-7,7),900-(i%2)*16)
    return write('garden-path',s,W,H)
# ---- pearl doors ----
PN='M416 742 V530 A184 184 0 0 1 784 530 V742 Z'; PI='M430 728 V530 A170 170 0 0 1 770 530 V728 Z'
def pic(n,c):
    b=rr(410,330,380,420,0,c[0])
    if n=='salah': # a tall niche with a lamp shining in it
        b+=''.join(pa(f'M600 520 L{f(600+300*math.cos(a-.07))} {f(520-300*math.sin(a-.07))} L{f(600+300*math.cos(a+.07))} {f(520-300*math.sin(a+.07))} Z',c[2],.45) for a in [i*math.pi/8 for i in range(9)])
        N=lambda m:f'M{484+m} 740 V{556+m*.4} C{484+m} {484+m*.7} {574+m*.3} {462+m*.7} 600 {388+m*1.5} C{626-m*.3} {462+m*.7} {716-m} {484+m*.7} {716-m} {556+m*.4} V740 Z'
        return b+pa(N(0),G1)+pa(N(12),P3)+pa(N(24),'#FFE9AE')+clip(N(24),ci(600,570,90,'#FFF6DA')+pa('M540 740 L560 672 H640 L660 740 Z','#2F9E96')+pa('M556 740 L570 682 H630 L644 740 Z','#7ACFC4'))+g(lamp(150),600,462)+''.join(star8(x,y,r,G1) for x,y,r in ((456,590,14),(744,590,14),(470,500,10),(730,500,10)))
    if n=='rayyan': # one great drop above a spring, between palms
        b+=ci(600,540,150,c[2],.45)+pa('M410 660 q24 -22 48 0 t48 0 t48 0 t48 0 t48 0 t48 0 t48 0 t48 0 V750 H410 Z','#D8F3FA')+pa('M410 690 q24 -18 48 0 t48 0 t48 0 t48 0 t48 0 t48 0 t48 0 t48 0 V750 H410 Z','#7CCBE6')
        b+=g(palm(170,.86,'#F2C75C','#D9A33F',(P1,P3,P2)),478,664)+g(palm(170,.86,'#F2C75C','#D9A33F',(P1,P3,P2)),722,664,1,0,True)
        return b+pa('M600 392 C640 470 676 512 676 562 A76 74 0 0 1 524 562 C524 512 560 470 600 392 Z',P3)+pa('M600 422 C632 484 660 520 660 562 A60 59 0 0 1 540 562 C540 520 568 484 600 422 Z','#5FBFE2')+pa('M600 422 C632 484 660 520 660 562 A60 59 0 0 1 612 619 C650 560 624 490 600 422 Z','#3FA3CF')+ln('M560 566 Q562 592 582 602','#FFFFFF',9)+ci(600,650,0.1,P1)
    rays=lambda y,o=.45:''.join(pa(f'M600 {y} L{f(600+340*math.cos(a-.07))} {f(y-340*math.sin(a-.07))} L{f(600+340*math.cos(a+.07))} {f(y-340*math.sin(a+.07))} Z',c[2],o) for a in [i*math.pi/10 for i in range(11)])
    if n=='jihad': # the high road: a path up a mountain to a star
        b+=rays(500)+ci(600,470,84,G1)+ci(600,470,68,G3)
        b+=pa('M410 750 V690 L486 590 L530 650 L600 474 L668 640 L716 580 L790 690 V750 Z',P1)+pa('M600 474 L668 640 L716 580 L790 690 V750 H610 L640 670 L596 610 L622 556 Z',c[2])+pa('M600 474 L566 560 L586 548 L600 566 L616 546 L634 558 Z','#FFFFFF')
        return b+ln('M600 740 C540 712 660 690 640 660 C620 630 570 640 584 604 C592 584 604 570 600 540',G2,13)+g(fstar(34,G2,G1),600,434)
    if n=='hajj': return b+rays(600)+''.join(star8(x,y,q,G1) for x,y,q in ((600,412,24),(524,448,13),(676,448,13),(466,520,11),(734,520,11)))+ci(600,412,8,P1)+pa('M410 690 Q600 656 790 690 V750 H410 Z',P1)+pa('M410 716 Q600 690 790 716 V750 H410 Z',P2)+g(kaaba(196),600,688)
    if n=='kazimin': # one big calm heart over still water
        b+=ci(600,540,150,c[2],.45)
        for d in (-1,1):
            b+=ln(f'M{600+d*8} 672 C{600+d*90} 676 {600+d*160} 620 {600+d*140} 520 C{600+d*132} 476 {600+d*108} 452 {600+d*84} 440',G1,9)
            for a,x,y in ((70,96,650),(130,128,604),(30,144,574),(110,142,530),(10,128,480),(60,40,674)): b+=leafp(40,14,P1,d*a,600+d*x,y)
        return b+heart(600,536,92,G1)+heart(600,536,78,P1)+heart(600,532,54,'#F08DB4')+heart(612,522,28,'#FBC4D8')+pa('M410 700 q24 -18 48 0 t48 0 t48 0 t48 0 t48 0 t48 0 t48 0 t48 0 V750 H410 Z','#BFE6F2')
    if n=='ayman': # an open arch with light and a path
        return b+rays(560,.7)+pa(arch(506,424,188,330),G2)+pa(arch(512,430,176,324),G1)+pa(arch(526,444,148,310),P3)+clip(arch(526,444,148,310),ci(600,560,86,G3,.7)+pa('M520 660 Q600 630 680 660 V750 H520 Z','#97D07F')+pa('M590 646 H610 L650 750 H550 Z',P2))+g(fstar(34,G2,G1),600,540)+''.join(g(bush(74,'green','#FFD0DB'),x,730) for x in (470,730))
    if n=='dhikr': return b+ci(600,520,150,c[2],.4)+beads(600,520,118,112,30,14,c=(P1,'#E3D0A0'),gold=10)+star8(600,520,62,G1)+star8(600,520,44,P1)+star8(600,520,28,c[0])+star8(600,520,14,G1)+ln('M600 634 V654',G1,8)+ci(600,650,12,G3)+pa('M584 660 H616 L626 716 H574 Z',G1)+ln('M592 668 L588 710 M608 668 L612 710',G2,5)
    if n=='quiz': return b+rays(540)+''.join(g(fstar(q,G2,G1),x,y) for x,y,q in ((470,520,20),(730,520,20),(500,430,16),(700,430,16),(478,660,18),(722,660,18)))+ci(600,556,112,G2)+ci(600,551,106,G1)+ci(600,551,88,P1)+qmark(600,544,118,c[0])
    # sadaqah: a tree whose fruit are hearts
    b+=ci(600,530,150,c[2],.45)+pa('M410 700 Q600 660 790 700 V750 H410 Z',c[1])+pa('M582 716 Q592 640 588 560 H612 Q608 640 618 716 Z',G1)+ln('M600 640 L540 566 M600 640 L660 566 M600 580 L560 500 M600 580 L640 500',G1,11)
    for a,x,y in ((-70,540,566),(-20,540,560),(70,660,566),(20,660,560),(-60,560,500),(60,640,500),(-24,580,470),(24,620,470),(-95,524,600),(95,676,600),(-30,508,540),(30,692,540)): b+=leafp(62,20,P1 if a%4 else P2,a,x,y)
    return b+''.join(heart(x,y,r,G1)+heart(x+2,y-3,r*.62,G3) for x,y,r in ((600,424,27),(520,474,22),(680,474,22),(478,560,20),(722,560,20),(560,534,17),(640,534,17),(540,626,16),(660,626,16)))
def pearl(n):
    c=JW[n]; s=pa(DW,P1)+clip(DW,rr(370,290,20,720,0,P2)+rr(810,290,20,720,0,P2))
    s+=pa(PN,G2)+pa('M416 738 V530 A184 184 0 0 1 784 530 V738 Z',G1)+pa(PI,c[1])+clip('M438 720 V530 A162 162 0 0 1 762 530 V720 Z',pic(n,c))
    # below: a carved panel on each half
    for k in (0,1):
        t=rr(620,778,164,190,14,G2)+rr(620,778,164,186,14,G1)+rr(630,788,144,166,8,c[0])+star8(702,871,66,c[1])+star8(702,871,54,P1)+star8(702,871,38,c[2])+star8(702,871,24,G1)+ci(702,871,8,P1)+''.join(pa(f'M{x} {y} h{34*a} q{-6*a} {28*b} {-34*a} {34*b} Z',G1) for x,y,a,b in ((636,794,1,1),(768,794,-1,1),(636,948,1,-1),(768,948,-1,-1)))
        s+=t if k else f'<g transform="translate(1200 0) scale(-1 1)">{t}</g>'
    s+=rr(597,300,6,700,0,'#C9AE74') if n!='quiz' else rr(597,300,6,152,0,'#C9AE74')+rr(597,650,6,350,0,'#C9AE74')
    for d in (-1,1): s+=ci(600+d*24,756,17,G2)+ci(600+d*24,754,13,G3)+f'<circle cx="{600+d*24}" cy="784" r="19" fill="none" stroke="{G2}" stroke-width="8"/>'
    return s
def warm(s): # the garden round the doorway, in sunrise colours
    for a,b in (('#A9DDF3','#8CC6EE'),('#EAF6EA','#FFE9CF'),('#FFF4D6','#FFD9BC')): s=s.replace(a,b)
    return s
def closed2(n): return write('gate-'+n,warm(around(0))+clip(DW,pearl(n))+ci(600,232,62,G2)+ci(600,228,56,P1)+g(sym(n),555,183,.3),1200,1200)
def view2(X=600,Y=600): # sunrise far inside: sky, light, peaks, a hill
    s='<defs>'+lin('v1',[(0,'#A9D6F2',1),(.5,'#FFF0D2',1),(1,'#FFE0BE',1)])+rad('v2','#FFFBE8',1,.7)+lin('v3',[(0,'#FFFFFF',1),(1,'#A8E0EE',1)])+lin('v4',[(0,'#D9F3F5',1),(1,'#55B7D3',1)])+'</defs><rect x="360" y="290" width="480" height="720" fill="url(#v1)"/>'
    s+=''.join(pa(f'M{X} {Y} L{f(X+460*math.cos(a-.06))} {f(Y-460*math.sin(a-.06))} L{f(X+460*math.cos(a+.06))} {f(Y-460*math.sin(a+.06))} Z','#FFFFFF',.5) for a in [i*math.pi/10 for i in range(11)])+glow('v2',X,Y,210)
    return s+pa('M360 700 L430 600 Q450 580 470 604 L520 668 L566 622 L640 700 L720 610 Q742 588 762 614 L840 700 V780 H360 Z','#D6CCEC')+pa('M360 740 Q470 690 600 726 Q730 690 840 740 V1010 H360 Z','#B9DFB4')
def opened2(n):
    s=view2()
    if n=='salah':
        s+=''.join(g(cypress(h),x,y) for x,y,h in ((500,800,190),(700,800,190)))+pa('M360 790 Q600 740 840 790 V1010 H360 Z','#97D07F')+g(tree(330,'blossom','#FFF3F5'),408,880)+g(tree(330,'blossom','#FFF3F5'),792,880)
        s+=pa('M360 880 Q600 840 840 880 V1010 H360 Z','#7DBE6A')+pa('M500 1004 L554 776 H646 L700 1004 Z','#1F7F78')+pa('M516 994 L563 786 H637 L684 994 Z',G1)+pa('M526 986 L569 794 H631 L674 986 Z','#3FA69C')+pa('M546 962 L572 850 C578 824 596 820 600 800 C604 820 622 824 628 850 L654 962 Z',P1)+star8(600,888,18,G1)+''.join(star8(x,972,8,G1) for x in (550,600,650))
        s+=''.join(g(lamp(h),x,y) for x,y,h in ((470,330,150),(730,330,150),(600,302,210)))+''.join(ci(x,y,7,'#F9BFCD') for x,y in ((470,940),(744,920),(716,964),(452,900)))
    if n=='rayyan':
        s+=pa('M400 1010 V640 Q430 560 510 566 L560 574 V860 H640 V574 L690 566 Q770 560 800 640 V1010 Z','#A99BC9')+pa('M640 574 L690 566 Q770 560 800 640 V860 H640 Z','#C2B5DC')+pa('M546 574 Q600 548 654 574 L664 850 H536 Z','url(#v3)')+ln('M572 600 V830 M600 590 V836 M630 604 V826','#8FD3E6',7)+pa('M400 660 Q430 566 520 566 Q470 600 440 660 Z M800 660 Q770 566 680 566 Q730 600 760 660 Z','#7DBE6A')
        s+=pa('M360 850 Q600 806 840 850 V1010 H360 Z','url(#v4)')+el(600,850,104,20,'#FFFFFF',0,.9)+''.join(ln(f'M{x} {y} q12 -8 26 0 t26 0','#FFFFFF',5,.9) for x,y in ((430,896),(690,900),(700,940),(424,944)))+g(palm(400,1.45),430,920)+g(palm(400,1.45),766,920,1,0,True)
        s+=pa('M360 900 Q420 880 470 1010 H360 Z M840 900 Q780 880 730 1010 H840 Z','#7DBE6A')+el(600,964,98,22,'#D9A33F')+el(600,955,98,22,G3)+''.join(el(x,y,17,24,'#8E4A2B',r)+el(x+4,y-6,5,9,'#C27A52',r) for x,y,r in ((556,938,60),(592,944,80),(642,942,100),(574,918,70),(616,916,95),(648,924,120)))
    if n=='sadaqah':
        s+=pa('M360 800 Q600 750 840 800 V1010 H360 Z','#97D07F')
        s+=g(bigtree(520),600,900)+''.join(ci(x,y,21,d)+ci(x+2,y-2,17,c)+ci(x+7,y-7,6,'#FFFFFF',.7) for x,y,c,d in ((438,560,'#EF6B6B','#CF4F55'),(516,476,'#F7CB4D','#D9A33F'),(604,432,'#EF6B6B','#CF4F55'),(694,470,'#F58F4E','#DB7436'),(766,560,'#F7CB4D','#D9A33F'),(556,570,'#F58F4E','#DB7436'),(652,560,'#EF6B6B','#CF4F55'),(486,636,'#F7CB4D','#D9A33F'),(720,636,'#EF6B6B','#CF4F55')))
        s+=pa('M360 920 Q600 880 840 920 V1010 H360 Z','#7DBE6A')+g(basket(),452,980,1.15)+g(basket(),748,980,1.15)+g(giftbox(),600,950,.5)
    L1=pa('M360 800 Q600 756 840 800 V1010 H360 Z','#97D07F'); L2=pa('M360 910 Q600 874 840 910 V1010 H360 Z','#7DBE6A')
    if n=='jihad': s+=pa('M360 880 V730 L452 610 L506 690 L608 440 L716 680 L764 610 L840 720 V880 Z','#A48CE4')+pa('M608 440 L716 680 L764 610 L840 720 V880 H630 L660 760 L600 680 L630 580 Z','#7F67CB')+pa('M608 440 L562 552 L590 538 L608 566 L630 534 L658 552 Z','#FFFFFF')+pa('M360 846 Q600 790 840 846 V1010 H360 Z','#97D07F')+ln('M600 1010 C500 940 720 900 620 850 C540 812 660 780 610 720 C580 684 636 640 610 590',P1,28)+''.join(g(cypress(h),x,y) for x,y,h in ((416,900,230),(790,900,230),(470,930,150),(740,930,150)))+glow('in',608,396,120,.9)+g(fstar(50,G2,G1),608,398)
    if n=='hajj': s+=pa('M360 780 Q600 740 840 780 V1010 H360 Z','#F5E8C8')+''.join(g(palm(300,1.35),x,860,1,0,x>600) for x in (424,776))+pa('M360 856 Q600 820 840 856 V1010 H360 Z','#FFFDF4')+el(600,900,186,30,'#E5D2A4')+g(kaaba(290),600,892)+''.join(star8(x,968,15,'#F2D592') for x in range(420,800,60))+g(fstar(26,G2,G1),600,392)+spark(500,430,16,G1)+spark(700,430,16,G1)
    if n=='kazimin': s+=pa('M360 830 Q600 790 840 830 V1010 H360 Z','url(#v4)')+''.join(ln(f'M{x} {y} q12 -8 26 0 t26 0','#FFFFFF',5,.9) for x,y in ((400,876),(740,872),(576,972),(730,990)))+pa('M440 872 Q600 806 760 872 Q600 912 440 872 Z','#7DBE6A')+ln('M600 862 C596 790 606 740 600 680','#8A5F3E',34)+ln('M600 750 L548 690 M600 736 L656 680','#8A5F3E',16)+heart(600,548,166,'#E27FA0')+heart(608,536,134,'#F4A7BE')+heart(624,514,80,'#FBD0DC')+''.join(ci(x,y,9,'#FFFFFF') for x,y in ((500,500),(540,600),(650,620),(710,520),(600,460),(600,680)))+g(dove(),478,940,1)+g(dove(),722,940,1,0,True)+heart(600,902,19,'#E8748A')
    if n=='ayman': s+=L1+''.join(g(cypress(260),x,830) for x in (486,714))+pa(arch(498,500,204,300),G2)+pa(arch(504,506,192,294),G1)+pa(arch(522,524,156,276),'#FFFFFF')+glow('in',600,640,170)+pa('M548 800 H652 L770 1010 H430 Z',P1)+pa('M548 800 H562 L470 1010 H430 Z M652 800 H638 L730 1010 H770 Z',G1)+''.join(star8(600,y,q,'#F2D592') for y,q in ((836,9),(884,13),(948,19)))+g(fstar(46,G2,G1),600,420)+''.join(g(tree(300,'blossom','#FFF3F5'),x,900) for x in (402,798))
    if n=='dhikr': s+=L1+pa('M566 776 C540 850 660 870 520 1010 H700 C740 900 640 850 634 776 Z','url(#v4)')+''.join(ln(f'M{x} {y} q10 -7 22 0 t22 0','#FFFFFF',5,.9) for x,y in ((590,850),(600,910),(570,966)))+''.join(g(palm(h,k),x,y,1,0,x>600) for x,y,h,k in ((512,826,200,.9),(690,826,200,.9),(424,930,310,1.4),(778,930,310,1.4)))+beads(600,300,166,250,27,15,math.pi*.5,math.pi*1.5,c=('#3FB39A','#1F8A77'),gold=6)+ln('M600 560 V590',G1,9)+pa('M584 588 H616 L626 648 H574 Z',G1)+ln('M592 596 L588 642 M608 596 L612 642',G2,5)
    if n=='quiz': s+=L1+''.join(g(tree(300,c_,f_),x,890) for x,c_,f_ in ((404,'lime','#EF6B6B'),(796,'green','#F58F4E')))+L2+rr(500,900,200,26,8,'#D2A06E')+rr(520,926,160,50,6,'#B07A50')+rr(490,972,220,22,8,'#D2A06E')+g(book(),600,860,.82)+glow('in',600,600,190,.9)+g(fstar(72,G2,G1),600,590)+g(fstar(36,G2,G1),486,650,1,-14)+g(fstar(36,G2,G1),714,650,1,14)+''.join(spark(x,y,17,G1) for x,y in ((510,470),(690,470),(600,430)))
    s+=''.join(g(rose(13,(('#F2879B','#DE647F','#FBB9C5'),('#FFF3EA','#F3D9C6','#F7C9B6'))[i%2]),x,y) for i,(x,y) in enumerate(((392,958),(414,980),(806,958),(788,984)))) if n!='sadaqah' else ''
    c=JW[n]; dr=pa('M0 0 L56 30 V712 L0 700 Z',P2)+pa('M8 36 L48 58 V440 L8 436 Z',G1)+pa('M13 44 L43 62 V432 L13 429 Z',c[0])+pa('M8 470 L48 474 V676 L8 668 Z',G1)+pa('M13 477 L43 480 V668 L13 661 Z',c[0])
    return write('gate-'+n+'-open',warm(around(1))+clip(DW,s)+g(dr,830,300)+g(dr,370,300,1,0,True),1200,1200)
# ---- the signs over the doors: each on a round of its own door's colour, so doors are easy to tell apart ----
def sign(n):
    c=JW[n]; s=ci(150,152,146,G2)+ci(150,149,142,G1)+ci(150,149,130,c[0])+pa('M150 19 A130 130 0 0 0 150 279 A152 152 0 0 1 150 19 Z',c[1])+ci(150,149,119,P3)
    return s+(qmark(150,142,150,c[0]) if n=='quiz' else g(sym(n),150-150*.76,(143 if n=='sadaqah' else 149)-150*.76,.76))
# ---- the ninth arch ----
def finale2():
    O='M40 820 V322 A260 260 0 0 1 560 322 V820 Z'; I='M112 820 V322 A188 188 0 0 1 488 322 V820 Z'
    s='<defs>'+rad('fg','#FFF0B8',.95,.55)+'</defs><ellipse cx="300" cy="420" rx="300" ry="420" fill="url(#fg)"/>'
    s+=pa(O,G2)+pa('M46 820 V322 A254 254 0 0 1 554 322 V820 Z',G1)+pa('M56 820 V322 A244 244 0 0 1 544 322 V820 Z',P1)+pa('M56 820 V322 A244 244 0 0 1 300 78 V90 A230 230 0 0 0 70 322 V820 Z',P2)+pa('M100 820 V322 A200 200 0 0 1 500 322 V820 Z',G2)+pa('M104 820 V322 A196 196 0 0 1 496 322 V820 Z',G1)
    K=[k for k in JW if k!='quiz']; P=[(78,y) for y in (610,516,422)]+[(300+222*math.cos(a),322+222*math.sin(a)) for a in [math.pi*(1+i/12) for i in (0,2,4)]]
    for i,(x,y) in enumerate(P):
        for X in (x,600-x): s+=star8(X,y,21,G1)+star8(X,y,16,JW[K[(i if X==x else i+4)%8]][0])+ci(X,y,5,P1)
    v=view2().replace('v1','f1').replace('v2','f2').replace('v3','f3').replace('v4','f4')
    s+=clip(I,g(v+pa('M360 770 Q600 730 840 770 V1010 H360 Z','#97D07F')+pa('M574 764 C540 850 660 870 520 1010 H700 C740 900 640 850 626 764 Z','url(#f4)')+''.join(ln(f'M{x} {y} q10 -7 22 0 t22 0','#FFFFFF',5,.9) for x,y in ((588,826),(604,880),(566,940)))+''.join(g(cypress(230),x,800) for x in (512,688))+g(tree(330,'blossom','#FFF3F5'),420,900)+g(tree(330,'green','#F58F4E'),780,900)+''.join(g(flower(70,q),x,1004) for x,q in ((410,'#F0788C'),(462,'#FFFFFF'),(740,'#B98AE6'),(790,'#F7A544')))+''.join(spark(x,y,q,G1) for x,y,q in ((500,470,17),(700,440,20),(600,380,16))),-300,-190,1))
    for k in (0,1): # roses climbing the feet
        t=''.join(leafp(44,15,('#5FA55A','#7ABF6B')[i%2],a,x,y) for i,(a,x,y) in enumerate(((-60,70,790),(50,70,770),(-40,84,730),(60,64,712),(-70,82,680),(30,72,668))))+''.join(g(rose(q,co),x,y) for x,y,q,co in ((52,780,20,('#F2879B','#DE647F','#FBB9C5')),(94,752,17,('#FFF3EA','#F3D9C6','#F7C9B6')),(58,718,18,('#F9B25E','#E8953A','#FFD69B')),(90,690,15,('#F2879B','#DE647F','#FBB9C5')),(66,656,13,('#FFF3EA','#F3D9C6','#F7C9B6'))))
        s+=t if not k else f'<g transform="translate(600 0) scale(-1 1)">{t}</g>'
    return s+rr(16,808,176,26,10,G2)+rr(16,804,176,24,10,P1)+rr(408,808,176,26,10,G2)+rr(408,804,176,24,10,P1)+ci(300,92,56,G2)+ci(300,89,51,G1)+ci(300,89,42,P3)+g(fstar(27,G2,G1),300,90)
def deed2(): # a cut gold star, its halves light and dark
    P=[((78 if i%2==0 else 37)*math.cos(i*math.pi/5-math.pi/2),(78 if i%2==0 else 37)*math.sin(i*math.pi/5-math.pi/2)) for i in range(10)]; d='M'+' L'.join(f'{f(x)} {f(y)}' for x,y in P)+' Z'
    s=f'<path d="{d}" fill="{G2}" stroke="{G2}" stroke-width="24" stroke-linejoin="round"/><path d="{d}" fill="{G1}" stroke="{G1}" stroke-width="12" stroke-linejoin="round"/>'
    for i in range(10): (x,y),(X,Y)=P[i],P[(i+1)%10]; s+=pa(f'M0 0 L{f(x)} {f(y)} L{f(X)} {f(Y)} Z',('#FFE08A','#F0B53C')[i%2])
    return g(s,100,108)+ci(76,84,7,'#FFFFFF',.85)+spark(172,32,18,G3)+spark(26,46,13,G3)
# ---- the wudu steps: the same plain parts, water poured from a gold jug, on a soft round of light blue ----
def jug(x,y,k=1,rot=0): # its spout tip at 0,0; the jug leans over from the right
    b=pa('M0 0 C26 6 40 30 66 34 L74 62 C40 60 18 26 0 0 Z',G2)+ln('M150 6 C206 0 214 74 158 88',G2,13)+pa('M72 -14 H146 C140 10 170 24 170 62 C170 104 144 118 109 118 C74 118 48 104 48 62 C48 24 78 10 72 -14 Z',G1)+pa('M72 -14 H92 C92 10 72 26 72 62 C72 98 88 112 109 118 C74 118 48 104 48 62 C48 24 78 10 72 -14 Z',G2)+rr(64,-26,90,16,8,G3)+rr(50,56,118,14,0,'#2F9E8F')+star8(112,63,12,P1)
    return g(b,x,y,k,rot)
def disc_(): return ci(200,200,192,'#D9F0F7',.75)+ci(200,200,170,'#EAF8FB',.8)
def wudu2():
    t=tap(214,72); o={}
    o['intention']=w_intention().replace('<g transform="translate(200 196)','<g transform="translate(200 200)')
    o['hands']=w_hands().replace(pour(200,96,250,40)+g(t,12,12,.94),pour(200,84,250,34)+jug(196,74,.92,-14)).replace(wd(336,150,.8),'').replace(wd(292,108,.6),'')
    o['mouth']=w_mouth(); o['nose']=w_nose(); o['face']=w_face(); o['head']=w_head()
    o['arms']=w_arms().replace(pour(150,70,176,40)+pour(236,70,190,34),pour(170,84,180,40)+jug(166,74,.92,-14)).replace(wd(300,116,.9),'')
    o['feet']=w_feet().replace(pour(262,60,226,42),pour(262,84,226,36)).replace(wd(324,130,1.0),'').replace(wd(352,192,.85),wd(346,214,.8))+jug(258,72,.74,-14)
    for n,q in o.items(): write('wudu/'+n,(ci(200,200,192,'#FFF3D6',.8) if n=='intention' else disc_())+g(q,200-200*.9,200-200*.9+2,.9),400,400)
if __name__=='__main__':
    path2(); write('finale-arch',finale2(),600,840); write('deed-star',deed2(),200,200); wudu2()
    for n in JW: closed2(n); opened2(n); write('symbols/'+n,sign(n),300,300)
