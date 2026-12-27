# Option B: the closed doors with the leaf in the gate's own colour instead of pearl; the jewel picture is unchanged
import inspect,gates2 as Q
s=inspect.getsource(Q.pearl).replace("def pearl(","def tinted(")
def r(a,b):
    global s
    assert a in s,a; s=s.replace(a,b)
r("s=pa(DW,P1)+clip(DW,rr(370,290,20,720,0,P2)+rr(810,290,20,720,0,P2))","s=pa(DW,c[0])+clip(DW,rr(370,290,22,720,0,c[1])+rr(808,290,22,720,0,c[2]))")
r("rr(630,788,144,166,8,c[0])+star8(702,871,66,c[1])","rr(630,788,144,166,8,c[1])+star8(702,871,66,c[0])")
r("'#C9AE74'","c[1]")
exec(s,Q.__dict__); Q.pearl=Q.tinted
if __name__=='__main__':
    for n in Q.JW: Q.closed2(n)
