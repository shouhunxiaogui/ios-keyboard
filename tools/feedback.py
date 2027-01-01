import array,subprocess,sys,wave
from pathlib import Path
source=Path(sys.argv[1]).resolve()
raw=Path(__file__).resolve().parents[1]/'app/src/main/res/raw'
raw.mkdir(exist_ok=True,parents=True)
samples=array.array('h',subprocess.check_output(['ffmpeg','-v','error','-i',str(source),'-map','0:a:0','-ac','1','-ar','44100','-f','s16le','-']))
if sys.byteorder!='little':samples.byteswap()
for name,peak in [('letter',204587),('erase',273558),('mode',42769),('action',152843)]:
 data=samples[peak-340:peak+900]
 level=max(map(abs,data))
 if len(data)!=1240 or not 280<=level<=390:raise ValueError('Reference audio mismatch')
 cut=array.array('h',(int(s*16000/level*min(1,i/90,(len(data)-i-1)/180)) for i,s in enumerate(data)))
 if sys.byteorder!='little':cut.byteswap()
 with wave.open(str(raw/(name+'.wav')),'wb') as out:
  out.setparams((1,2,44100,0,'NONE','NONE'))
  out.writeframes(cut.tobytes())
