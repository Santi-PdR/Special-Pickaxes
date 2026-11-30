#!/usr/bin/env python3
"""Real Forge client + integrated-server gallery under Xvfb. Uses only a disposable copy of the smoke world."""
import json,os,pathlib,queue,re,shutil,signal,subprocess,threading,time
root=pathlib.Path.cwd();out=root/'build/client-smoke';out.mkdir(parents=True,exist_ok=True)
tooltip_flag=root/'run/client-tooltip-visible.flag';tooltip_flag.unlink(missing_ok=True)
ack=root/'run/client-capture-ack.txt';ack.unlink(missing_ok=True)
gallery_flag=root/'run/gallery-captured.flag';gallery_flag.unlink(missing_ok=True)
aim_request=root/'run/client-aim-scene.txt';aim_request.unlink(missing_ok=True)
for name in ['initial-captured', 'live-request', 'live-ack']:
 (root/('run/client-pouch-'+name+'.flag')).unlink(missing_ok=True)
(root/'run/client-pouch-live-ack.tmp').unlink(missing_ok=True)
world=root/'run/saves/ArtifactSmoke'
if world.exists():shutil.rmtree(world)
shutil.copytree(root/'build/packaged-smoke/smoke-world',world)
pack=world/'datapacks/artifact-gallery';functions=pack/'data/artifact_gallery/functions';functions.mkdir(parents=True,exist_ok=True)
(pack/'pack.mcmeta').write_text(json.dumps({'pack':{'pack_format':15,'description':'Disposable CI gallery (not mod worldgen)'}}))
for name in ['load','tick']:
 p=pack/f'data/minecraft/tags/functions/{name}.json';p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps({'values':['artifact_gallery:'+name]}))
(functions/'load.mcfunction').write_text('scoreboard objectives add artifactAge dummy\n')
(functions/'tick.mcfunction').write_text('''scoreboard players add @a artifactAge 1
execute as @a[scores={artifactAge=1}] run gamemode creative @s
execute as @a[scores={artifactAge=1}] run tp @s 0 65 14 180 -14
execute as @a[tag=!artifact_gallery,scores={artifactAge=60..}] run function artifact_gallery:setup
''')
from mining_catalog import IDS as ids, live_mode_keys
from client_input_gate import ClientInputGate
input_gate=ClientInputGate()
# Keep the display gallery order from the asset catalog, but drive captures in
# ArtifactKind enum order so the server and client agree on every acknowledgement index.
scene_ids=['palimpsest','fault_choir','eventide','paradox_crucible','interregnum','worldloom','icarus','hollow_axiom','exodium','iridium','hellspec','worldbreaker','seam_ripper']
if set(scene_ids)!=set(ids):raise SystemExit('Client scene order no longer covers the full playable pickaxe catalog')
scenes=[id+'-'+mode for id in scene_ids for mode in live_mode_keys(id)]
commands=['tag @s add artifact_gallery','fill -9 65 0 9 74 16 minecraft:air','fill -9 64 -1 9 64 17 minecraft:polished_andesite','fill -9 65 0 9 74 0 minecraft:black_concrete','fill -9 74 0 9 74 16 minecraft:sea_lantern','time set noon','weather clear','gamerule doDaylightCycle false','gamerule doMobSpawning false','tp @s 0 65 14 180 -14','clear @s']
for i,id in enumerate(ids):
 x=-6+(i%5)*3;y=72.5-(i//5)*2.1
 commands.append(f'give @s specialpickaxes:{id}')
 commands.append(f'''summon minecraft:item_display {x} {y} 3 {{item:{{id:"specialpickaxes:{id}",Count:1b}},item_display:"gui",billboard:"center",brightness:{{block:15,sky:15}},transformation:{{scale:[1.5f,1.5f,1.5f],translation:[0.0f,0.0f,0.0f],left_rotation:[0.0f,0.0f,0.0f,1.0f],right_rotation:[0.0f,0.0f,0.0f,1.0f]}}}}''')
 commands.append(f'''summon minecraft:text_display {x} {y-0.85} 3 {{text:'{{"text":"{id}","color":"white"}}',billboard:"center",alignment:"center",background:0,line_width:200}}''')
commands+=['tellraw @s {"text":"ARTIFACT_CLIENT_SMOKE_READY"}']
(functions/'setup.mcfunction').write_text('\n'.join(commands)+'\n')
(root/'run/options.txt').write_text('tutorialStep:none\npauseOnLostFocus:false\nrenderDistance:4\nsimulationDistance:5\nmaxFps:30\nguiScale:2\nsoundCategory_music:0.0\nlang:es_es\n')
# Forge's early splash-window handoff can time out with Xvfb/llvmpipe.
# Disable only that bootstrap window; Minecraft's real rendered game window and
# every screenshot/control assertion remain mandatory. This is disposable CI config.
fml=root/'run/config/fml.toml';fml.parent.mkdir(parents=True,exist_ok=True)
config=fml.read_text() if fml.exists() else ''
config=re.sub(r'(?m)^earlyWindowControl\s*=.*$', 'earlyWindowControl = false', config) if re.search(r'(?m)^earlyWindowControl\s*=',config) else config+'\nearlyWindowControl = false\n'
fml.write_text(config)
(out/'alsoft.conf').write_text('[general]\nrt-prio=0\ndrivers=null\n')
env=dict(os.environ,DISPLAY=':99',LIBGL_ALWAYS_SOFTWARE='1',ALSOFT_DRIVERS='null',ALSOFT_CONF=str(out/'alsoft.conf'),NO_AT_BRIDGE='1')
xlog=open(out/'xvfb.log','w');xvfb=subprocess.Popen(['Xvfb',':99','-screen','0','1280x720x24','-ac'],stdout=xlog,stderr=subprocess.STDOUT)
# Compile once: source-launching Java for every capture wastes the fixed client deadline.
helper=out/'robot-classes';helper.mkdir(exist_ok=True)
subprocess.run(['javac','-d',str(helper),str(root/'tools/CaptureScreen.java')],check=True,timeout=30)
proc=None;lines=queue.Queue();captured=[];ready=None;success=False;gallery_done=False;ux=set();activation_pending=None
def capture_screen(path,action=None):
 args=['java','-Djava.awt.headless=false','-cp',str(helper),'CaptureScreen',str(path)]
 if action:args.append(action)
 subprocess.run(args,env=env,check=True,timeout=20)
def press_screen(action):
 subprocess.run(['java','-Djava.awt.headless=false','-cp',str(helper),'CaptureScreen','--press',action],env=env,check=True,timeout=20)
try:
 for _ in range(100):
  if pathlib.Path('/tmp/.X11-unix/X99').exists():break
  if xvfb.poll() is not None:raise RuntimeError('Xvfb failed to start')
  time.sleep(0.1)
 proc=subprocess.Popen(['./gradlew','runClient','-PclientSmoke','--stacktrace'],env=env,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,bufsize=1,start_new_session=True)
 def read():
  for line in proc.stdout:lines.put(line)
 threading.Thread(target=read,daemon=True).start()
 deadline=time.monotonic()+1100
 next_progress=time.monotonic()+45
 progress_id=None
 while time.monotonic()<deadline:
  if os.environ.get('GH_TOKEN') and time.monotonic()>=next_progress:
   markers=[s.strip() for s in captured if any(m in s for m in ['ARTIFACT_UX_READY_','SCENE_ACTIVATED_','SUPREME_','CONTROL_','CLIENT_INPUT_','KEY_BINDINGS_REGISTERED'])][-8:]
   payload={'name':'Live client diagnostics','head_sha':os.environ['GITHUB_SHA'],'status':'in_progress','output':{'title':'Disposable client progress (not release approval)','summary':f"Run {os.environ['GITHUB_RUN_ID']}; captures={len(list(out.glob('*.png')))}; activated scenes={len(ux)}",'text':'\n'.join(markers) or 'Waiting for client gallery'}}
   endpoint=f"repos/{os.environ['GITHUB_REPOSITORY']}/check-runs"+(f'/{progress_id}' if progress_id else '')
   report=subprocess.run(['gh','api','--method','PATCH' if progress_id else 'POST',endpoint,'--input','-'],input=json.dumps(payload),text=True,capture_output=True,timeout=20)
   if report.returncode==0:progress_id=json.loads(report.stdout)['id']
   next_progress=time.monotonic()+60
  try:line=lines.get(timeout=1)
  except queue.Empty:
   if proc.poll() is not None:break
   line=''
  if line:
   captured.append(line);print(line,end='')
   if '[CHAT]' in line and 'ARTIFACT_CLIENT_SMOKE_READY' in line:ready=time.monotonic()
  if ready and not gallery_done and time.monotonic()-ready>8:
   capture_screen(str(out/'gallery.png'))
   capture_screen(str(out/'gallery-clean.png'), 'clean')
   # F1 is toggled back so subsequent screenshots include real tooltips and HUD.
   capture_screen(str(out/'gallery-hud.png'), 'clean')
   capture_screen(str(out/'inventory.png'), 'inventory')
   capture_screen(str(out/'inventory-closed.png'), 'inventory')
   gallery_done=True;gallery_flag.write_text("ready")
  if '[CHAT]' in line and 'ARTIFACT_UX_READY_' in line:
   id=line.strip().split('ARTIFACT_UX_READY_',1)[1]
   if id not in scenes:raise RuntimeError('Unexpected client artifact')
   tooltip_flag.write_text('tooltip capture only')
   capture_screen(str(out/('ux-'+id+'.png')))
   capture_screen(str(out/('ux-shift-'+id+'.png')), 'shift')
   tooltip_flag.unlink(missing_ok=True)
   # Wait for actual rendering and closure instead of racing the GUI with sleeps.
   input_gate.begin(id)
   press_screen('manual')
   activation_pending=time.monotonic()
  operation=input_gate.observe(line)
  if operation=='capture_and_close':
   capture_screen(str(out/('manual-'+input_gate.scene+'.png')))
   press_screen('close')
   activation_pending=time.monotonic()
  elif operation=='prepare_activation':
   pending=aim_request.with_suffix('.tmp');pending.write_text(input_gate.scene);pending.replace(aim_request)
   activation_pending=time.monotonic()
  elif operation in ('activate','confirm'):
   capture_screen(str(out/('world-view-'+input_gate.scene+'.png')))
   press_screen(operation)
   activation_pending=time.monotonic()
  if '[CHAT]' in line and 'SCENE_ACTIVATED_' in line:
   id=line.strip().split('SCENE_ACTIVATED_',1)[1]
   if id not in scenes:raise RuntimeError('Unexpected scene activation')
   input_gate.complete(id)
   activation_pending=None
   capture_screen(str(out/('action-'+id+'.png')))
   if id=='interregnum-domain':capture_screen(str(out/'stasis-domain-active.png'))
   if id=='worldloom-quarry':capture_screen(str(out/'worldloom-quarry-active.png'))
   ux.add(id);i=scenes.index(id)
   if i+1<len(scenes) and scenes[i+1].rsplit('-',1)[0]==id.rsplit('-',1)[0]:
    press_screen('mode')
   pending=ack.with_suffix('.tmp');pending.write_text(str(i));pending.replace(ack)
  if '[CHAT]' in line and 'ICARUS_FLIGHT_READY' in line:
   press_screen('third')
   # One Robot invocation presses X and captures 620ms later, inside the 1.6s thrust.
   # Compiling another helper after the observation marker captured the NEXT fixture.
   capture_screen(str(out/'icarus-ascent.png'), 'alternate')
  if '[CHAT]' in line and 'ICARUS_FLIGHT_OK ' in line:
   # Restore first person before the original control sequence toggles third person.
   press_screen('third')
   press_screen('third')
  if '[CHAT]' in line and 'FAULTSONG_QUAKE_READY' in line:
   capture_screen(str(out/'faultsong-quake.png'),'alternate')
  if '[CHAT]' in line and 'SOLAR_RENEWAL_READY' in line:
   capture_screen(str(out/'solar-renewal.png'),'alternate')
  if '[CHAT]' in line and 'WORLDLOOM_CAUSEWAY_READY' in line:
   capture_screen(str(out/'worldloom-causeway.png'),'alternate')
  if '[CHAT]' in line and 'PARADOX_REVERSAL_READY' in line:
   capture_screen(str(out/'paradox-reversal.png'),'alternate')
  if '[CHAT]' in line and 'AXIOM_VOIDSTRIDE_READY' in line:
   capture_screen(str(out/'axiom-voidstride.png'),'alternate')
  if '[CHAT]' in line and 'HELLSPEC_FORGE_READY' in line:
   capture_screen(str(out/'hellspec-forge.png'),'alternate')
  if '[CHAT]' in line and 'WORLDBREAKER_CHALLENGE_READY' in line:
   capture_screen(str(out/'worldbreaker-challenge.png'),'alternate')
  if '[CHAT]' in line and 'EXODIUM_JUDGMENT_READY' in line:
   capture_screen(str(out/'exodium-judgment.png'),'alternate')
  if '[CHAT]' in line and 'EVENTIDE_VEIL_READY' in line:
   capture_screen(str(out/'eventide-veil.png'),'alternate')
  if '[CHAT]' in line and 'CURIO_KEY_READY' in line:
   capture_screen(str(out/'curios-key-before.png'))
   press_screen('curio')
  if '[CHAT]' in line and 'CURIO_KEY_OK' in line:
   capture_screen(str(out/'curios-key-after.png'))
  if '[CHAT]' in line and 'POUCH_MENU_READY' in line:
   press_screen('pouch')
  if '[CHAT]' in line and 'POUCH_MENU_OPEN' in line:
   capture_screen(str(out/'pouch-menu.png'))
   (root/'run/client-pouch-initial-captured.flag').write_text('captured')
  if '[CHAT]' in line and 'POUCH_MENU_UPDATED' in line:
   capture_screen(str(out/'pouch-live-updated.png'))
   press_screen('close')
  if '[CHAT]' in line and 'ARTIFACT_UX_COMPLETE' in line:
   if ux!=set(scenes):raise RuntimeError('Incomplete graphical artifact validation')
   capture_screen(str(out/'third-person.png'), 'third')
   capture_screen(str(out/'control-activate.png'), 'activate')
  if '[CHAT]' in line and 'CONTROL_ACTIVE' in line:
   capture_screen(str(out/'control-cancel.png'), 'cancel')
  if '[CHAT]' in line and 'SUPREME_READY' in line:
   # Return from the control-test third-person view to first person for an unobscured cut.
   for view in ['front','first']:
    capture_screen(str(out/('supreme-camera-'+view+'.png')), 'third')
   capture_screen(str(out/'supreme-executing.png'), 'activate')
  if '[CHAT]' in line and 'SUPREME_COMPLETE' in line:
   capture_screen(str(out/'supreme-complete.png'))
   success=True;break
  if activation_pending and time.monotonic()-activation_pending>45:
   raise RuntimeError('Client scene '+str(input_gate.scene)+' stalled at '+str(input_gate.stage)+' within 45 seconds')
finally:
 # PNG originals and JPEG review copies are encoded from the exact same Robot capture.
 import hashlib
 manifest=[{'original':p.name,'sha256':hashlib.sha256(p.read_bytes()).hexdigest(),'review_copy':p.with_suffix('.jpg').name,'review_sha256':hashlib.sha256(p.with_suffix('.jpg').read_bytes()).hexdigest()} for p in out.glob('*.png') if p.with_suffix('.jpg').exists()]
 (out/'image-manifest.json').write_text(json.dumps(manifest,indent=2)+'\n')
 # Save the runtime log BEFORE the intentional termination of the disposable graphical client.
 latest=root/'run/logs/latest.log'
 if latest.exists():shutil.copy2(latest,out/'client.log')
 (out/'console.log').write_text(''.join(captured))
 if proc and proc.poll() is None:
  os.killpg(proc.pid,signal.SIGTERM)
  try:proc.wait(timeout=20)
  except subprocess.TimeoutExpired:os.killpg(proc.pid,signal.SIGKILL);proc.wait()
 xvfb.terminate();xvfb.wait(timeout=10);xlog.close()
if not any('CURIO_KEY_OK' in s for s in captured):raise SystemExit('Missing real Curios slot and physical equipped-key verification')
if not any('POUCH_MENU_OK' in s for s in captured):raise SystemExit('Missing physical pouch menu verification')
if not any('POUCH_LIVE_RENDER_OK' in s for s in captured):raise SystemExit('Missing real rendered pouch live-update verification')
if not any('POUCH_MENU_UPDATED' in s for s in captured):raise SystemExit('Missing server acknowledgement of rendered pouch live update')
if not (out/'pouch-live-updated.png').exists():raise SystemExit('Missing real live-updated pouch capture')
if not success:raise SystemExit('Graphical client did not enter the artifact gallery before its deadline')
if not any('ICARUS_FLIGHT_OK ' in s for s in captured):raise SystemExit('Missing real survival-client ascent verification')
if not any('ICARUS_CEILINGS_OK' in s for s in captured):raise SystemExit('Missing real survival-client ceiling excavation verification')
if not any('ICARUS_SURFACE_OK ' in s for s in captured):raise SystemExit('Missing real survival-client deep surface exit verification')
if not any('ICARUS_LANDING_OK' in s for s in captured):raise SystemExit('Missing real survival-client safe landing verification')
if not any('ICARUS_NATIVE_LOOT_OK ' in s for s in captured):raise SystemExit('Missing real survival-client deep ascent loot conservation')
if not any('WORLDLOOM_NATIVE_LOOT_OK ' in s for s in captured):raise SystemExit('Missing real survival-client uncollected loot verification')
manual_frames=[s for s in captured if 'MANUAL_SCREEN_RENDERED ' in s]
if len(manual_frames)<len(scenes):raise SystemExit('Not every live manual scene rendered: '+str(len(manual_frames)))
if any(not (out/('manual-'+scene+'.png')).exists() for scene in scenes):raise SystemExit('Missing real manual capture')
# latest.log rotates at midnight. Keep all positive markers AND errors from the
# complete captured process stream instead of accepting only the post-rotation tail.
runtime_logs=[out/'client.log',out/'console.log']
subprocess.run(['python3','tools/validate_runtime_logs.py',*[str(log) for log in runtime_logs]],check=True)
text='\n'.join(log.read_text(errors='replace') for log in runtime_logs).lower()
for issue in ['missing texture','unable to load model','unable to bake','using missing texture']:
 if issue in text:raise SystemExit('Client resource error: '+issue)
for id in scenes:
 for phase in ['normal','shift']:
  if 'tooltip_validated '+id+'-'+phase not in text:raise SystemExit('Missing tooltip verification: '+id+' '+phase)
print('GRAPHICAL_CLIENT_GALLERY_OK; UX_ARTIFACTS='+str(len(ux))+'; NORMAL_AND_SHIFT='+str(2*len(scenes)))

assert "control_active" in text and "control_cancelled" in text
print("KEYBOARD_TO_SERVER_ACTIVATE_CANCEL_OK")

assert "supreme_executing" in text and "supreme_complete" in text
print("SUPREME_CONNECTED_FRONT_AND_BARRIER_VERIFIED")

assert "key_bindings_registered_and_rebound_ok" in text

if not any('STASIS_BARRIER_OK ' in s for s in captured):raise SystemExit('Missing restored Stasis barrier activation')

if not any('FAULTSONG_QUAKE_OK ' in s for s in captured):raise SystemExit('Missing real keyboard/network Faultsong quake validation')

if not any('SOLAR_RENEWAL_OK ' in s for s in captured):raise SystemExit('Missing real survival keyboard/network solar rescue validation')

if not any('WORLDLOOM_CAUSEWAY_OK ' in s for s in captured):raise SystemExit('Missing real survival keyboard/network paid causeway validation')

if not any('PARADOX_REVERSAL_OK ' in s for s in captured):raise SystemExit('Missing real survival keyboard/network native projectile reversal')

if not any('AXIOM_VOIDSTRIDE_OK ' in s for s in captured):raise SystemExit('Missing real survival keyboard/network safe Axiom blink')

if not any('HELLSPEC_FORGE_OK ' in s for s in captured):raise SystemExit('Missing real survival keyboard/network native offhand forging')

if not any('EVENTIDE_VEIL_OK ' in s for s in captured):raise SystemExit('Missing real survival keyboard/native AI Eventide cloak validation')

if not any('EXODIUM_JUDGMENT_OK ' in s for s in captured):raise SystemExit('Missing real keyboard delayed native stellar judgment')

if not any('WORLDBREAKER_CHALLENGE_OK ' in s for s in captured):raise SystemExit('Missing real keyboard/native Titan aggro challenge')
