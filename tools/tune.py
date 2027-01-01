from pathlib import Path
import wave,math,struct
root=Path(__file__).resolve().parent
for name,level,cutoff in [('letter',.076,8200),('erase',.073,6400),('action',.079,7000),('mode',.074,7400)]:
 with wave.open(str(root/'taps'/(name+'.wav'))) as f:
  sr=f.getframerate();raw=struct.unpack('<%dh'%f.getnframes(),f.readframes(f.getnframes()))
 peak=max(map(abs,raw));start=max(0,next(i for i,x in enumerate(raw) if abs(x)>peak*.1)-37)
 signal=[];low=0;high=0
 for i,x in enumerate(raw[start:start+int(.021*sr)]):
  high+=(x-high)*(1-math.exp(-math.tau*115/sr))
  low+=(x-high-low)*(1-math.exp(-math.tau*cutoff/sr))
  signal.append(low*min(1,i/29)*math.exp(-max(0,i/sr-.003)*150))
 amp=32767*level/math.sqrt(sum(x*x for x in signal)/(sr*.012))
 samples=[round(30000*math.tanh(x*amp/30000)*min(1,(len(signal)-1-i)/72)) for i,x in enumerate(signal)]
 with wave.open(str(root.parent/'app/src/main/res/raw'/(name+'.wav')),'wb') as f:
  f.setparams((1,2,sr,0,'NONE','NONE'));f.writeframes(struct.pack('<%dh'%len(samples),*samples))
 print(name,'attack-ms',round(next(i for i,x in enumerate(samples) if abs(x)>900)*1000/sr,2),'peak',max(map(abs,samples)),'rms',round(math.sqrt(sum(x*x for x in samples)/len(samples))))
