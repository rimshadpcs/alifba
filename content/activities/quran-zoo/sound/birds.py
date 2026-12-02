# The bird calls of the Quran zoo's ambience. Then, with ffmpeg: brown noise (120-900 Hz, slow
# tremolo) and pink noise (800-3200 Hz, faster tremolo) for the water, mixed with these calls;
# the last 6 s are cross-faded into the first 6 s so the 40 s result loops without a seam.
# Bird calls for the Quran zoo's ambience, made from sine sweeps: no recordings, so no licence.
import math, random, struct, wave
SR = 22050
LEN = 46.0
rnd = random.Random(3)
buf = [0.0] * int(SR * LEN)
def tone(t0, dur, f0, f1, amp, vib=0.0, vibf=0.0, harm=0.25):
    n = int(dur * SR); s0 = int(t0 * SR); ph = 0.0
    for i in range(n):
        t = i / n
        f = f0 + (f1 - f0) * t + vib * math.sin(2 * math.pi * vibf * i / SR)
        ph += 2 * math.pi * f / SR
        env = math.sin(math.pi * t) ** 1.5
        v = amp * env * (math.sin(ph) + harm * math.sin(2 * ph))
        j = s0 + i
        if 0 <= j < len(buf): buf[j] += v
def whistle(t, pitch):              # two notes, down then up: a soft "tee-oo"
    tone(t, .18, pitch * 1.25, pitch, .22)
    tone(t + .24, .22, pitch * .9, pitch * 1.3, .2)
def trill(t, pitch):                # a quick run of chirps
    for k in range(rnd.randint(5, 9)):
        tone(t + k * .07, .05, pitch * 1.1, pitch * .9, .14)
def warble(t, pitch):               # a wavering song
    tone(t, .6, pitch, pitch * 1.05, .16, vib=pitch * .08, vibf=14)
def chirp(t, pitch):                # one bright chirp
    tone(t, .09, pitch * .8, pitch * 1.4, .18)
calls = [whistle, trill, warble, chirp, chirp]
t = 1.2
# Calls come every few seconds, now near, now far; none in the last 6 s, which are mixed into the start
while t < LEN - 7.5:
    call = rnd.choice(calls)
    pitch = rnd.choice((2200, 2600, 3000, 3400, 3900))
    near = rnd.random()
    before = buf[:]
    call(t, pitch)
    if near < .5:  # a far bird: quieter
        s0 = int(t * SR)
        for j in range(s0, min(len(buf), s0 + SR)): buf[j] = before[j] + (buf[j] - before[j]) * .45
    if rnd.random() < .35:  # sometimes another bird answers
        rnd.choice(calls)(t + rnd.uniform(.7, 1.4), rnd.choice((2400, 2900, 3500)))
    t += rnd.uniform(1.8, 4.2)
peak = max(abs(v) for v in buf) or 1
with wave.open('birds.wav', 'w') as w:
    w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
    w.writeframes(b''.join(struct.pack('<h', int(v / peak * .8 * 32767)) for v in buf))
print('ok')
