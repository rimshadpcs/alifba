# Synthesises the journey's action sounds: short, soft, made from sine tones and filtered noise.
# No recordings and nothing downloaded, so there is nothing to license. Re-run to regenerate:
#   python3 scripts/make-journey-sounds.py <android res/raw> <ios Journey/Sounds>
# The plain "that worked" sound is the app's own button click, not one of these.
import math, random, struct, wave, sys, os
SR = 44100
random.seed(7)
def silence(sec): return [0.0] * int(SR * sec)
def tone(f0, f1, sec, decay, vol=1.0, phase=0.0):
    n = int(SR * sec); out = []; ph = phase
    for i in range(n):
        t = i / n
        ph += 2 * math.pi * (f0 + (f1 - f0) * t) / SR
        out.append(vol * math.sin(ph) * math.exp(-decay * i / SR))
    return out
def noise(sec, decay, vol=1.0, smooth=1, attack=0.0):
    n = int(SR * sec); raw = [random.uniform(-1, 1) for _ in range(n)]
    out = []; acc = 0.0
    for i in range(n):
        acc += (raw[i] - acc) / smooth          # one-pole low-pass: bigger smooth = duller
        a = min(1.0, i / (SR * attack)) if attack else 1.0
        out.append(vol * acc * a * math.exp(-decay * i / SR))
    return out
def highpass(x, k=0.9):
    out = []; prev_in = 0.0; prev = 0.0
    for v in x:
        prev = k * (prev + v - prev_in); prev_in = v; out.append(prev)
    return out
def mix(*parts):
    n = max(len(p) for p in parts); out = [0.0] * n
    for p in parts:
        for i, v in enumerate(p): out[i] += v
    return out
def seq(*parts):
    out = []
    for p in parts: out += p
    return out
def at(sec, part): return silence(sec) + part
def save(name, x, peak=0.55):
    m = max(abs(v) for v in x) or 1.0
    fade = int(SR * 0.004)
    data = [v / m * peak for v in x]
    for i in range(min(fade, len(data))):
        data[-1 - i] *= i / fade
    for d in sys.argv[1:]:
        with wave.open(os.path.join(d, name + '.wav'), 'wb') as w:
            w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
            w.writeframes(b''.join(struct.pack('<h', int(max(-1, min(1, v)) * 32767)) for v in data))
    print(name, '%.2fs' % (len(data) / SR))

def snip_once(): return mix(highpass(noise(0.035, 90, 0.9)), tone(3400, 2600, 0.06, 70, 0.35))
save('journey_snip', mix(snip_once(), at(0.13, snip_once())))
save('journey_clip', mix(highpass(noise(0.012, 200, 1.0)), tone(1900, 1500, 0.05, 90, 0.5), at(0.02, tone(240, 180, 0.05, 60, 0.3))))
def blip(start, f): return at(start, tone(f, f * 1.5, 0.07, 38, 0.5))
save('journey_pour', mix(noise(0.55, 4, 0.22, smooth=6, attack=0.08), *[blip(0.05 + i * 0.07 + random.uniform(0, 0.03), random.uniform(480, 1100)) for i in range(7)]))
save('journey_clink', mix(tone(2300, 2250, 0.16, 32, 0.6), tone(3150, 3100, 0.12, 45, 0.4), tone(170, 120, 0.07, 55, 0.5), at(0.06, tone(2700, 2650, 0.1, 50, 0.25))))
save('journey_knock', mix(noise(0.05, 80, 0.8, smooth=5), tone(260, 170, 0.12, 34, 0.9), at(0.09, noise(0.08, 40, 0.15, smooth=3))))
save('journey_cloth', noise(0.3, 9, 1.0, smooth=10, attack=0.07))
save('journey_thud', mix(tone(170, 110, 0.16, 26, 1.0), noise(0.04, 90, 0.2, smooth=8)), peak=0.45)
save('journey_sparkle', mix(tone(1047, 1047, 0.2, 16, 0.6), at(0.07, tone(1319, 1319, 0.2, 16, 0.6)), at(0.14, tone(1568, 1568, 0.3, 12, 0.7)), at(0.14, tone(3136, 3136, 0.2, 20, 0.15))))
save('journey_stamp', mix(tone(130, 80, 0.2, 22, 1.0), noise(0.06, 70, 0.5, smooth=4), at(0.03, tone(520, 500, 0.08, 40, 0.15))))
# Twinkle: a scatter of quick, high, bell-like notes with a shimmer above them
notes = [2093, 2637, 3136, 2349, 3520, 2794]
save('journey_twinkle', mix(*[at(i * 0.055, mix(tone(f, f, 0.22, 20, 0.5), tone(f * 2.01, f * 2.01, 0.12, 34, 0.12))) for i, f in enumerate(notes)]), peak=0.4)
# The footstep (journey_footstep.wav) is not made here: it is a recording, the first 0.16 s of
# "footstep-on-wood-high-heel" from GFX Sounds, converted to mono 44.1 kHz. This script leaves it alone.
