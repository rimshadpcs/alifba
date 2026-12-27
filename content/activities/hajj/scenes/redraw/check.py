import subprocess
from concurrent.futures import ThreadPoolExecutor
N='ihram tawaf zamzam sai trim-umrah mina arafat muzdalifah jamarat-aqabah sacrifice shave-trim tawaf-ifadah days-mina tawaf-wada'.split()
def px(p):
    b=subprocess.run(['ffmpeg','-v','error','-i',p,'-f','rawvideo','-pix_fmt','rgb24','-'],capture_output=True).stdout
    return len(b)==1920*1080*3,[tuple(b[(y*1920+x)*3:(y*1920+x)*3+3]) for y in(0,1079) for x in range(1920)]
def one(t):
    (a,p),(b,q)=px(t[0]),px(t[1]); return t[1],a and b,max(max(abs(u-v) for u,v in zip(s,r)) for s,r in zip(p,q))
with ThreadPoolExecutor(3) as e:
    for r in e.map(one,[(f'now/{n}.webp',f'new/day/{n}.webp') for n in N]+[(f'now-umrah/{n}.webp',f'new/night/{n}.webp') for n in N[:5]]): print(*r)
