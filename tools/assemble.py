"""按实际游戏帧和 OpenAL 写入进度同步声画，拼接三段实机。"""
from pathlib import Path
import re
import subprocess

root = Path(__file__).resolve().parents[1]
takes = root/'run/capture'
output = root/'dist'
output.mkdir(exist_ok=True)
inputs, filters, streams = [], [], []
for i, (route, start, duration) in enumerate([('village',1.3,11.6),('plains',1.9,11.2),('cherry',1.3,11.5)]):
    log = (takes/f'{route}.log').read_text()
    mark = int(re.search(r'audioByte=(\d+)',log)[1])
    # WAVE_FORMAT_EXTENSIBLE，48 kHz、立体声、每个采样 16 位。
    offset = (mark-68)/(48000*4)
    video, audio = takes/f'{route}.mp4', takes/f'{route}.wav'
    inputs.extend(['-ss',str(start),'-t',str(duration),'-i',str(video),
                   '-ss',str(offset+start),'-t',str(duration),'-i',str(audio)])
    stats = subprocess.run(['ffmpeg','-hide_banner','-ss',str(offset+start),'-t',str(duration),
                            '-i',str(audio),'-af','volumedetect','-f','null','-'],capture_output=True,check=True)
    peak = float(re.search(rb'max_volume: ([-.0-9]+)',stats.stderr)[1])
    gain = min(23, -3-peak)
    print(route, 'start', offset, 'peak',peak,'gain',gain)
    filters.append(f'[{2*i}:v]setpts=PTS-STARTPTS[v{i}]')
    filters.append(f'[{2*i+1}:a]asetpts=PTS-STARTPTS,volume={gain}dB,afade=t=in:d=0.06,afade=t=out:st={duration-.14}:d=0.14[a{i}]')
    streams.append(f'[v{i}][a{i}]')

filters.append(''.join(streams)+'concat=n=3:v=1:a=1[game][audio]')
subprocess.run(['ffmpeg','-loglevel','error','-y',*inputs,'-filter_complex',';'.join(filters),
                '-map','[game]','-map','[audio]','-c:v','libx264','-preset','medium','-crf','18',
                '-maxrate','30M','-bufsize','45M','-threads','6','-pix_fmt','yuv420p','-r','30',
                '-c:a','aac','-b:a','192k','-movflags','+faststart',str(output/'Farbound-Gameplay.mp4')],check=True)
