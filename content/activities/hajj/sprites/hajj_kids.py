# The Hajj and Umrah boy and girl, 50 x 100 units, drawn at 320 x 640. The clothes are separate layers of the same box, laid over
# the figure in this order: feet, waist, body, shoulders, head. A worn piece must hide all of what it replaces.
SK,SD,SL,BL='#F0C29A','#DDA47A','#F9D6B4','#EE9484'
HR,HD,HL='#4B3327','#372419','#6E4C39'
INK='#33231B'
def E(x,y,a,b,c,o=1,r=0): return f'<ellipse cx="{x}" cy="{y}" rx="{a}" ry="{b}" fill="{c}"'+(f' opacity="{o}"' if o<1 else '')+(f' transform="rotate({r} {x} {y})"' if r else '')+'/>'
def P(d,c,o=1): return f'<path d="{d}" fill="{c}"'+(f' opacity="{o}"' if o<1 else '')+'/>'
def L(d,c,w,o=1): return f'<path d="{d}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"'+(f' opacity="{o}"' if o<1 else '')+'/>'
_n=[0]
def C(d,s): _n[0]+=1; i=f'k{_n[0]}'; return f'<clipPath id="{i}"><path d="{d}"/></clipPath><g clip-path="url(#{i})">{s}</g>'
def shape(d,c,s=''): return P(d,c)+C(d,s)
HEAD='M25 5.2 C33.6 5.2 38.8 11 38.8 19 C38.8 27.6 32.6 33 25 33 C17.4 33 11.2 27.6 11.2 19 C11.2 11 16.4 5.2 25 5.2 Z'
def face(): # the same on the figure and inside the headscarf, so it does not jump when the scarf goes on
    s=''
    for d in (-1,1):
        x=25+d*5.3
        s+=E(25+d*8.3,24.3,2.7,1.75,BL,.55)
        s+=E(x,20.4,1.95,2.5,INK)+E(x+.65,19.4,.78,.9,'#FFFFFF')+E(x-.6,21.5,.4,.45,'#FFFFFF',.75)
        s+=L(f'M{x-1.6} {15.9+(.35 if d<0 else -.1)} Q{x} {14.8} {x+1.6} {15.9+(.35 if d>0 else -.1)}',HL,.75)
    s+=L('M24.2 23.6 Q25 24.3 25.8 23.6',SD,.75)
    m='M22.1 26 Q25 27 27.9 26 Q27.6 29.4 25 29.4 Q22.4 29.4 22.1 26 Z'
    return s+shape(m,'#8E3F3A',P('M20 25 H30 V26.7 Q25 27.5 20 26.7 Z','#FFFFFF')+E(25,29.7,1.8,1.1,'#EE8A83'))
def head(): return ''.join(E(25+d*13.6,21,2.5,3,SK if d>0 else SD)+E(25+d*13.8,21.2,1.2,1.6,SD if d>0 else '#C98F68') for d in (-1,1))+shape(HEAD,SK,P('M8 0 H17 C12.6 8 12.6 26 19 34 H8 Z',SD,.45)+E(32,11,8,5,SL,.38))
def arm(d,c0,c1,w,y=56): # from the shoulder down, a little away from the body
    x=25+d*11.4; e=25+d*16.2; return L(f'M{x} 38.5 Q{e+d*.2} 46 {e} {y}',c0 if d>0 else c1,w)
def hand(d):
    x=25+d*16.3; a=SK if d>0 else SD; return E(x-d*2.5,57.2,1.15,2.2,a,1,d*24)+E(x,58.6,3,3.5,a,1,-d*6)+L(f'M{x-.7} 60.9 V59.6 M{x+.8} 60.9 V59.6',SD if d>0 else '#C98F68',.4)
def foot(d,x): a=SK if d>0 else '#E6B288'; return P(f'M{x-3} 93 C{x-3.4} 95 {x-4.6} 96.3 {x-4.4} 97.6 Q{x-4.2} 98.8 {x} 98.8 Q{x+4.2} 98.8 {x+4.4} 97.6 C{x+4.6} 96.3 {x+3.4} 95 {x+3} 93 Z',a)+''.join(E(x+k,97.8,.82,.75,SL if d>0 else SK) for k in (-2.9,-1.35,.2,1.7,3.05))
def leg(x,y0,d): return P(f'M{x-3.1} {y0} H{x+3.1} L{x+2.8} 95 H{x-2.8} Z',SK if d>0 else '#E6B288')
def neck(): return P('M20.8 30 H29.2 V36.5 Q25 39.5 20.8 36.5 Z',SD)
# ---- the boy ----
def boy():
    T,TD,TL='#3FA79B','#2E8A82','#66C2B4'; K,KD,KL='#D2AA72','#B98E58','#E2C08E'
    s=''.join(leg(x,80,d)+foot(d,x) for x,d in ((19.4,-1),(30.6,1)))
    tr='M13.6 55 H36.4 L36.6 86 Q31 88 25.9 86.4 L25 66 L24.1 86.4 Q19 88 13.4 86 Z'
    s+=shape(tr,K,P('M10 50 H18 L17.4 90 H10 Z',KD)+P('M24.6 62 L26.2 62 L29.4 90 H24 Z',KD,.8)+P('M10 83.4 H40 V90 H10 Z',KL)+P('M10 83.4 H17.4 V90 H10 Z',KD,.8)+L('M33.4 58 Q31.6 62 35.6 63.6',KD,.7))
    s+=''.join(arm(d,SK,SD,5.6)+hand(d) for d in (-1,1))+neck()
    for d in (-1,1):
        X=lambda v:25+d*v; q=f'M{X(7)} 34.5 C{X(12.4)} 34 {X(15.6)} 37 {X(17.6)} 41.6 L{X(20)} 47 Q{X(16)} 49.4 {X(11.6)} 48.2 L{X(9)} 40 Z'
        s+=shape(q,T if d>0 else TD,L(f'M{X(20.6)} 46.8 Q{X(16)} 49 {X(11)} 48',TL if d>0 else T,2.4))
    bd='M17.6 34.4 Q25 40.6 32.4 34.4 Q37.4 35.2 38.4 40 L37.2 58.4 Q25 61 12.8 58.4 L11.6 40 Q12.6 35.2 17.6 34.4 Z'
    s+=shape(bd,T,P('M8 30 H16.4 L17.2 62 H8 Z',TD)+P('M8 45 Q25 48 42 45 V49 Q25 52 8 49 Z','#FFF3D6')+P('M8 45 H16.8 L17 50.6 Q12 50 8 49 Z','#E5D3A8')+P('M8 50.4 Q25 53.4 42 50.4 V51.8 Q25 54.8 8 51.8 Z',TL,.8))
    s+=L('M17.9 34.8 Q25 41.2 32.1 34.8',TL,1.5)+head()+face()
    h='M10.9 20.6 C8.6 9.6 15 1.6 25.6 1.8 C36 2 41.4 9.4 39.1 20.6 C38.3 18.6 38 16 36.6 13.6 C33 14.4 30.6 13 29.4 11.2 C28 13.6 23.6 14.6 20 13.4 C17 12.6 14.4 13.6 13.2 15.6 C12.2 17.2 12 19 10.9 20.6 Z'
    return s+shape(h,HR,P('M6 0 H18 C13 6 11.6 12 11.4 22 H6 Z',HD)+L('M27 4.4 C32 4.8 35.6 7.4 36.8 11 M23 5.2 C27.6 6 30.6 8 31.6 10',HL,1.1))+P('M23.4 2.6 C23.6 .6 26 -.2 27.8 .6 C26.8 1 26.6 1.6 27 2.8 Z M27 3 C28 1.2 30.2 1 31.6 2.2 C30.4 2.4 30 3 30 4 Z',HR)
def boy_waist(): # izar: the lower ihram cloth, wrapped from the waist, one edge over the other
    d='M12.2 52.6 Q25 55.6 37.8 52.6 C38.6 64 39.8 78 40 90 Q25 94 10 90 C10.2 78 11.4 64 12.2 52.6 Z'
    return shape(d,'#FFFFFF',P('M5 48 H18.2 C17.6 64 17 80 17 96 H5 Z','#DFE6EE')+P('M26.4 54 C28 68 31 82 34.4 95 H31.2 C28 82 25.6 68 24.6 54 Z','#CFD8E2')+L('M21.6 60 Q21 76 21.8 90 M36 60 Q36.8 74 37 89','#E3E9F0',.9)+P('M5 88.2 Q25 92.2 45 88.2 V90 Q25 94 5 90 Z','#EEF2F6'))+shape('M11.8 52.2 Q25 55 38.2 52.2 V56.4 Q25 59.4 11.8 56.4 Z','#F4F7FA',P('M5 50 H18 V60 H5 Z','#CFD8E2')+L('M18 56.6 Q26 57.4 38 55.2','#D9E1E9',.7))
def boy_shoulders(): # rida: the upper cloth over both shoulders, crossing in front
    d='M18.6 33.2 Q25 37.6 31.4 33.2 C38.4 33.6 43 36.6 44.4 43 L46.4 51 Q42 54.6 37.4 52 L38.2 58.4 Q25 62 11.8 58.4 L12.6 52 Q8 54.6 3.6 51 L5.6 43 C7 36.6 11.6 33.6 18.6 33.2 Z'
    s=P('M0 30 H14 C13 40 13.6 50 15.6 62 H0 Z','#DFE6EE')+P('M17.6 33 C22 42 32 50 42 54 L41 58 C30 54 19.6 45.6 14.6 34.6 Z','#CFD8E2')+L('M22 34.6 C26 42 34 48.4 42.4 51 M27.6 35.4 C31 40.6 37 45.4 43.6 47.6','#E3E9F0',.9)+L('M15.4 45 C18.4 50.6 23 55 29.6 58.6 M15.6 52 C17 55 19 57 22 59','#D5DDE6',.8)
    return shape(d,'#FFFFFF',s)+L('M18.9 33.7 Q25 38.4 31.1 33.7','#E3E9F0',1)
def boy_feet():
    s=''
    for x,d in ((19.4,-1),(30.6,1)):
        s+=P(f'M{x-5.2} 97.6 Q{x-5.4} 99.6 {x-3.6} 99.7 H{x+3.6} Q{x+5.4} 99.6 {x+5.2} 97.6 Q{x} 99.4 {x-5.2} 97.6 Z','#7E5230')+shape(f'M{x-4.3} 95.2 Q{x} 92.6 {x+4.3} 95.2 L{x+4.8} 97.2 Q{x} 94.8 {x-4.8} 97.2 Z','#B87E4B',P(f'M{x-6} 90 H{x-2} V99 H{x-6} Z','#96623A'))+L(f'M{x} 94.4 L{x+.3} 97.6','#96623A',1)
    return s
# ---- the girl ----
def girl():
    T,TD,TL='#F2909B','#DB6E80','#FAB9BE'; K,KD,KL='#A98BD6','#8D6DBE','#C5AEE6'
    s=P('M11.6 14 C8.4 24 8.6 34 11.4 41 Q18 44.4 25 42 Q32 44.4 38.6 41 C41.4 34 41.6 24 38.4 14 Z',HR)+P('M11.6 14 C8.4 24 8.6 34 11.4 41 Q14 42.4 17 42.6 C13 34 13 24 15 14 Z',HD)
    s+=''.join(leg(x,86,d)+foot(d,x) for x,d in ((20,-1),(30,1)))
    s+=shape('M14.8 54 H35.2 C36.6 66 38.6 78 39.4 88.4 Q25 92.4 10.6 88.4 C11.4 78 13.4 66 14.8 54 Z',K,P('M5 50 H19 C18 66 17 80 17.4 94 H5 Z',KD)+L('M24 60 C23.6 72 23.8 82 24.4 91 M30.4 60 C31.4 72 32.6 82 33.4 90',KD,1,.8)+P('M5 84.4 Q25 88.6 45 84.4 V86 Q25 90.2 5 86 Z',KL))
    s+=neck()+''.join(hand(d)+arm(d,T,TD,6.6,54.6)+L(f'M{25+d*16.2-2.9} 55.6 H{25+d*16.2+2.9}',TL if d>0 else T,1.5) for d in (-1,1))
    s+=shape('M17.6 34.4 Q25 40.6 32.4 34.4 Q37 35.2 37.8 40 L36.6 57.4 Q25 60.4 13.4 57.4 L12.2 40 Q13 35.2 17.6 34.4 Z',T,P('M8 30 H17 L17.8 62 H8 Z',TD)+''.join(E(x,y,.75,.75,'#FFF3D6',.9) for x,y in ((22,44),(28,42.6),(33.6,45),(25,49),(31,50.6),(21,53.6),(27,55.4),(34.4,54)))) # a soft dotted top
    s+=P('M25 38.4 C21.6 35 17.8 34.4 16.8 35.6 C17.2 39.6 21 41.6 25 38.4 Z M25 38.4 C28.4 35 32.2 34.4 33.2 35.6 C32.8 39.6 29 41.6 25 38.4 Z','#FFF3D6')
    s+=shape(HEAD,SK,P('M8 0 H17 C12.6 8 12.6 26 19 34 H8 Z',SD,.45)+E(32,11,8,5,SL,.38))+face()
    h='M10.4 25 C7.8 10.4 14 2 25 2 C36 2 42.2 10.4 39.6 25 C38.4 23.6 37.8 20 36.8 16.6 C32 15.8 28 12.8 26.6 9.4 C24.6 13.4 18.6 16.6 13.4 16.8 C12.4 20 11.6 23.6 10.4 25 Z'
    return s+shape(h,HR,P('M5 0 H17 C12 7 11 14 11.4 26 H5 Z',HD)+L('M27.6 5 C32.8 6 36.2 9.4 37 13.6 M30.6 9 C31.8 11 33.8 12.4 36 13',HL,1.1))+E(37.6,13.4,1.7,1.7,'#F2909B')+''.join(E(37.6+a,13.4+b,1.5,1.5,'#FAB9BE') for a,b in ((-2.1,-.6),(2,-.8),(-1,1.9),(1.5,1.7),(0,-2.2)))+E(37.6,13.4,1.2,1.2,'#F6C445')
DR,DD,DL='#5A86D8','#4369B9','#86A9EA'
def girl_body(): # a long loose dress, to the ankles and the wrists
    s=''
    for d in (-1,1):
        s+=L(f'M{25+d*11} 39 Q{25+d*16.2} 46 {25+d*16.3} 54',DR if d>0 else DD,9.4)+shape(f'M{25+d*16.3-5.2} 53.6 H{25+d*16.3+5.2} L{25+d*16.3+5} 57 H{25+d*16.3-5} Z',DL if d>0 else DR)
    dr='M17.2 33.6 Q25 38 32.8 33.6 Q38 34.6 38.8 40.4 C39 58 41.6 78 43 92.6 Q25 97.4 7 92.6 C8.4 78 11 58 11.2 40.4 Q12 34.6 17.2 33.6 Z'
    s+=shape(dr,DR,P('M0 30 H17.6 C17.8 52 15.4 76 14.8 98 H0 Z',DD)+L('M22.6 58 C22 72 21.4 84 21.6 95 M30 56 C31.4 70 33 82 34 94',DD,1.1,.8)+L('M36 60 C37.2 70 38.6 82 39.4 91',DL,.9,.7)+P('M0 88.2 Q25 92.8 50 88.2 V90 Q25 94.6 0 90 Z',DL)+L('M25 44 V57','#DDE8FB',.7)+''.join(E(25,y,.95,.95,'#FFFFFF') for y in (47,51,55)))
    return s
def girl_head(): # the headscarf, wrapped under the chin with one end over the shoulder; the face again in its opening
    N,ND,NL='#2B3A67','#1F2B50','#4E619A'
    d='M25 1.2 C36.4 1.2 42.6 9 42 20 C41.8 27 43 31.6 46 37.6 C47 40.4 45.6 42.4 43 43.4 Q25 50.4 7 43.4 C4.4 42.4 3 40.4 4 37.6 C7 31.6 8.2 27 8 20 C7.4 9 13.6 1.2 25 1.2 Z'
    s=shape(d,N,P('M0 0 H18 C10.6 8 10.6 26 13.6 34 C11 40 12 46 15 50 H0 Z',ND)+P('M35.6 25 C39 28 42 31 45.4 36.6 C39 43.4 26 47.4 9 45.6 L9.8 41 C22 41.4 32 37 35.6 25 Z',NL,.5)+L('M12.6 37.6 C19 38.4 26 37.4 31 34 M31 5.4 C35.6 8 38.2 12.6 38.4 18',NL,.9,.9)+L('M20 44.4 C28 44.6 37 42.2 43 37.6',ND,.8))
    o='M25 6.8 C32.4 6.8 36.6 12 36.6 19 C36.6 27.2 31.2 33.6 25 33.6 C18.8 33.6 13.4 27.2 13.4 19 C13.4 12 17.6 6.8 25 6.8 Z'
    return s+L(o,NL,1.7)+shape(o,SK,P('M8 0 H17.6 C14.6 9 14.6 25 20 35 H8 Z',SD,.45)+E(31,11,7,4,SL,.38)+P('M10 4 H40 V15 C37 11.6 31 10.6 25 10.6 C19 10.6 13 11.6 10 15 Z','#6A7DB8')+P('M10 4 H19 C16.6 7 15.6 9.4 15.2 12.4 L10 15 Z','#5364A0'))+face()
def girl_feet(): return ''.join(shape(f'M{x-4.9} 98 C{x-5.2} 95 {x-3} 92.4 {x} 92.4 C{x+3} 92.4 {x+5.2} 95 {x+4.9} 98 Q{x} 100.4 {x-4.9} 98 Z','#2B3A67',P(f'M{x-6} 90 H{x-1.8} Q{x-3.4} 95 {x-2.6} 100 H{x-6} Z','#1F2B50')+E(x+1.6,95.2,1.7,1,'#5A6DA6'))+P(f'M{x-4.9} 97.6 Q{x} 99.8 {x+4.9} 97.6 V98.6 Q{x} 100.8 {x-4.9} 98.6 Z','#EDE6D6') for x in (20,30))
ALL={'figure_man':boy,'wear_man_feet':boy_feet,'wear_man_waist':boy_waist,'wear_man_shoulders':boy_shoulders,'figure_woman':girl,'wear_woman_feet':girl_feet,'wear_woman_body':girl_body,'wear_woman_head':girl_head}
