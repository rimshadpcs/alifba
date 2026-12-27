import subprocess,os
from concurrent.futures import ThreadPoolExecutor as T
def info(p): return subprocess.run(['ffprobe','-v','error','-show_entries','stream=width,height,pix_fmt','-of','csv=p=0',p],capture_output=True,text=True).stdout.strip()
def alpha(p,w,h): return subprocess.run(['ffmpeg','-v','error','-i',p,'-vf','format=rgba,alphaextract','-f','rawvideo','-pix_fmt','gray','-'],capture_output=True).stdout
N=sorted(os.path.relpath(os.path.join(d,f),'now/art') for d,_,F in os.walk('now/art') for f in F if f.endswith('.webp'))
M=sorted(os.path.relpath(os.path.join(d,f),'new') for d,_,F in os.walk('new') for f in F if f.endswith('.webp'))
print('missing',set(N)-set(M),'extra',set(M)-set(N))
A={}
def one(p):
    a,b=info('now/art/'+p),info('new/'+p); w,h,x=b.split(','); w,h=int(w),int(h); r=[]
    if a!=b: r.append(f'DIFF {a} vs {b}')
    if 'a' in x:
        d=alpha('new/'+p,w,h); A[p]=(d,w,h); e=dict(top=max(d[:w]),bottom=max(d[-w:]),left=max(d[::w]),right=max(d[w-1::w])); e={k:v for k,v in e.items() if v>8}
        if e: r.append(f'touches {e}')
    return p,os.path.getsize('now/art/'+p)//1024,os.path.getsize('new/'+p)//1024,r
with T(4) as t: R=list(t.map(one,M))
for r in R:
    if r[3]: print(r)
print(len(M),'pictures, KB now',sum(r[1] for r in R),'new',sum(r[2] for r in R))

