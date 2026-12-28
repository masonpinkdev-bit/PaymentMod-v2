# Synthesizes the original sound effects (needs numpy and ffmpeg).
import numpy as np, subprocess, json, os
SR = 44100
out = 'src/main/resources/assets/donutfx/sounds'
def t(d): return np.arange(int(SR*d))/SR
def tone(f, d, dec=2): x=t(d); return np.sin(2*np.pi*f*x)*np.exp(-dec*x)
def sweep(a, b, d): x=t(d); return np.sin(2*np.pi*(a*x+(b-a)*x*x/(2*d)))*np.sin(np.pi*x/d)
def noise(d, dec, seed=1): x=t(d); return np.random.default_rng(seed).uniform(-1,1,len(x))*np.exp(-dec*x)
def boom(d=1.5): x=t(d); return np.sin(2*np.pi*(90*x-22*x*x))*np.exp(-2.5*x)
def mix(*parts):
    n = max(int(o*SR)+len(s) for o,s in parts); r = np.zeros(n)
    for o,s in parts: i=int(o*SR); r[i:i+len(s)] += s
    return r/np.abs(r).max()*0.85
def chord(fs, d, dec): return sum(tone(f,d,dec) for f in fs)/len(fs)
S = {
 'golden_god': mix((0,boom()),(0.1,chord([262,330,392,523],3,0.9))),
 'void_collapse': mix((0,sweep(600,40,2.2)),(2,boom(2)),(0,0.3*sweep(55,50,3))),
 'galaxy': mix(*[(i*0.14,tone(f,1.6,3)) for i,f in enumerate([523,659,784,988,1175,1568])]),
 'divine': mix((0,chord([392,494,587,784,1175],3.5,0.6)),(0,0.2*sweep(1000,2400,2))),
 'money_storm': mix(*[(i*0.07,tone(1800+(i*397)%1400,0.25,18)) for i in range(28)]),
 'dimensional': mix((0,sweep(120,1400,1.4)),(0.2,0.5*sweep(180,900,1.6)),(1.4,boom())),
 'overload': mix((0,sweep(80,2000,1.8)),(1.8,boom(2)),(1.8,0.7*noise(1.5,3)),(1.9,chord([330,415,494,660],2,1.2))),
 'royal': mix(*[(o,chord([f,f*2,f*3],l,1.5)) for o,f,l in [(0,349,0.4),(0.3,349,0.4),(0.6,466,0.5),(1.1,587,2)]]),
 'phoenix': mix((0,noise(2,1.5,3)*np.linspace(0,1,int(SR*2))*0.4),(0.3,sweep(300,1500,1.6)),(1.7,boom())),
 'storm_crown': mix((0,noise(0.4,8,4)),(0.15,boom(2)),(0.9,0.6*noise(1.2,4,5)),(0.9,boom())),
}
events = {}
for name, s in S.items():
    subprocess.run(['ffmpeg','-loglevel','error','-y','-f','f32le','-ar',str(SR),'-ac','1','-i','-','-c:a','libvorbis',f'{out}/{name}.ogg'],
                   input=s.astype('<f4').tobytes(), check=True)
    events[name] = {'sounds': ['donutfx:'+name]}
json.dump(events, open(out+'/../sounds.json','w'))
