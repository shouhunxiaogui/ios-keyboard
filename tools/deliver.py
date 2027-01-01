import hashlib,json,re,struct,zipfile
from pathlib import Path

root=Path(__file__).resolve().parents[1]
build=root/'app/build'
release=build/'outputs/apk/release'
meta=json.loads((release/'output-metadata.json').read_text())
element=meta['elements'][0]
source=release/element['outputFile']
linked=build/'intermediates/linked_resources_binary_format/release/processReleaseResources/linked-resources-binary-format-release.ap_'
version=element['versionName']
assert meta['applicationId']=='by.sss.shouhunxiaogui' and re.fullmatch(r'by\.sss\.\d{4}\.\d{2}\.\d{2}',version)
out=root/('去他妈的安卓键盘_'+version+'_unsigned.apk')
required={'AndroidManifest.xml','resources.arsc','res/xml/method.xml','classes.dex','assets/pinyin.bin','assets/emoji.tsv','assets/ice.lex','assets/nine.lex','assets/stroke.lex','assets/licenses/Glasmio-NOTICE.txt','assets/licenses/Glasmio-Apache-2.0.txt','assets/swipe_words.txt','assets/swipe_words_zh.txt','assets/wetype.lex','assets/voice/en.zip','assets/voice/cn.zip','lib/arm64-v8a/libvosk.so','lib/arm64-v8a/libjnidispatch.so'} | {'res/raw/'+s+'.wav' for s in ('letter','erase','mode','action','listen_on','listen_off')}
with zipfile.ZipFile(source) as original,zipfile.ZipFile(linked) as resource:
 assert not original.testzip() and not resource.testzip()
 assert not any(re.search('^META-INF/.*[.](RSA|DSA|EC|SF)$',s) for s in original.namelist())
 assert b'APK Sig Block 42' not in source.read_bytes()
 data={s:original.read(s) for s in original.namelist()}
 if 'AndroidManifest.xml' not in data or 'resources.arsc' not in data:
  for s in resource.namelist():data[s]=resource.read(s)
 for img in (root/'app/src/main/res/drawable-nodpi').glob('*.png'):assert any(v.endswith('/'+img.name) for v in data),img.name
 assert all('lib/'+abi+'/libglasmio_liquid_menu_sdf.so' in data for abi in ('arm64-v8a','armeabi-v7a','x86','x86_64'))
 assert required.issubset(data),required.difference(data)
 assert version.encode('utf-16le') in data['AndroidManifest.xml'] or version.encode() in data['AndroidManifest.xml']
 for p in (root/'app/src/main/assets').rglob('*'):
  if p.is_file():assert data['assets/'+str(p.relative_to(root/'app/src/main/assets'))]==p.read_bytes()
 for p in (root/'app/src/main/res/raw').glob('*.wav'):assert data['res/raw/'+p.name]==p.read_bytes()
 dex=[v for k,v in data.items() if re.fullmatch(r'classes\d*.dex',k)]
 for cls in ['Optics','Finish','Dial','MaterialSettingsKt','io/github/neoruaa/glasmio/glass/GlassSurfaceKt','io/github/neoruaa/glasmio/glass/NativeGlassCompletionKt','io/github/neoruaa/glasmio/glass/NavigationGlassMaterial','io/github/neoruaa/glasmio/glass/GlassDiffusionKt','io/github/neoruaa/glasmio/glass/GlassBackdropKt','GlassScene','ModernMetrics','ModernControlsKt','SwipeFrameLayout','EmojiText','BlurCompat','KeyAlign','KeySound','StrokeIndex','DeleteGate','ClipShelf','FrostKt','IOSKeyboardService','MainActivity','KeyboardInput','PinyinEngine','EmojiCatalog','NineDecoder','NinePadKt','EmojiHints','FooterKeysKt','KeyFeedback','KeyboardLayout','KeySurfaceKt','EmojiPanelKt','VoicePermissionActivity','Dictation','CandidatesKt','Reference','CandidateManager','CandidateRanker','SceneDetector','org/vosk/Recognizer','io/github/neoruaa/glasmio/ui/GlassControlsKt','io/github/neoruaa/glasmio/ui/GlasmioSliderKt','io/github/neoruaa/glasmio/ui/ControlLensBackgroundKt','io/github/neoruaa/glasmio/ui/NavigationTabMotion','io/github/neoruaa/glasmio/glass/NativeControlLensKt','SettingsArt','PlateLight','KeyboardCrystalKt','MaterialChoiceKt','io/github/neoruaa/glasmio/ui/IosMenusKt','io/github/neoruaa/glasmio/ui/MenuPanelMotion','io/github/neoruaa/glasmio/glass/LiquidMenuMorphMotion','io/github/neoruaa/glasmio/glass/LiquidMenuMorphSurfaceKt','io/github/neoruaa/glasmio/glass/NativeControlGlassKt']:
  assert any((('L' if '/' in cls else 'Lby/sss/shouhunxiaogui/')+cls+';').encode() in blob for blob in dex),cls
 print('entries',len(data),'dex',len(dex),'manifest',len(data['AndroidManifest.xml']),'arsc',len(data['resources.arsc']))
 with zipfile.ZipFile(out,'w') as apk:
  for name,blob in data.items():
   info=zipfile.ZipInfo(name,(2026,1,1,0,0,0));info.external_attr=0o100644<<16
   if name.endswith(('.so','.arsc','.wav','.lex','.zip','.prof','.profm')):
    alignment=16384 if name.endswith('.so') else 4
    pad=(-(apk.fp.tell()+30+len(name.encode())))%alignment
    if pad:
     while pad<6:pad+=alignment
     info.extra=struct.pack('<HHH',0xd935,pad-4,alignment)+bytes(pad-6)
   else: info.compress_type=zipfile.ZIP_DEFLATED
   apk.writestr(info,blob)
with zipfile.ZipFile(out) as apk,out.open('rb') as f:
 assert apk.testzip() is None and len(apk.infolist())==len(data)
 for item in apk.infolist():
  if item.compress_type:continue
  f.seek(item.header_offset+26);n,m=struct.unpack('<HH',f.read(4))
  assert (item.header_offset+30+n+m)%(16384 if item.filename.endswith('.so') else 4)==0,item.filename
print(out.name,out.stat().st_size,hashlib.sha256(out.read_bytes()).hexdigest())
