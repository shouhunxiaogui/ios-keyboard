import hashlib,subprocess,sys,wave
from pathlib import Path
folder=Path(__file__).resolve().parents[1]/'app/src/main/res/raw'
for source,name,digest in [('begin_record','listen_on','221a65af148fc5a16fdd228ec1fc52f62af03c2d1706f957fcc7b89a3c147f6f'),('end_record','listen_off','400607dea8ff2ee5e2c35d35095cb738994f04bdc3766432bde82e7fcc689726')]:
 path=folder/(name+'.wav')
 if len(sys.argv)==2:subprocess.run(['ffmpeg','-nostdin','-loglevel','error','-y','-i',str(Path(sys.argv[1])/(source+'.caf')),'-map_metadata','-1','-c:a','copy',str(path)],check=True)
 with wave.open(str(path)) as w:
  assert w.getframerate()==44100 and w.getnchannels()==1 and w.getsampwidth()==2
  assert hashlib.sha256(w.readframes(w.getnframes())).hexdigest()==digest
  print(name,w.getnframes(),digest)
