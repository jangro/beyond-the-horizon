"""Draws the BTH Tweaks icon: the pack's pixel-art spyglass crossed with a wrench.
Writes icon.png (512px, CurseForge) and the 128px in-game logo. Run from tools/bthtweaks."""
from PIL import Image
im=Image.open('../../kubejs/config/packicon.png').convert('RGBA')
spy=im.resize((16,16),Image.NEAREST)
L,M,D,O=(226,228,234,255),(170,174,186,255),(110,114,128,255),(38,36,44,255)
HEAD=["...BB..",
      "...BBB.",
      "....BBB",
      "BB...BB",
      "BBB.BBB",
      ".BBBBB.",
      "..BBBB."]
body=set()
for y,r in enumerate(HEAD):
    for x,c in enumerate(r):
        if c=='B': body.add((x+1,y+1))
for i in range(6,14):           # 2-wide diagonal shaft
    body.add((i,i)); body.add((i+1,i)) if i<13 else None
body.add((13,14)); body.add((14,14)); body.add((14,13))  # rounded end
out=Image.new('RGBA',(16,16),(0,0,0,0))
for (x,y) in body:
    # light on the up-left facing side, dark on the down-right
    top=(x,y-1) not in body
    bottom=(x,y+1) not in body and (x+1,y) not in body
    out.putpixel((x,y), D if bottom else L if top else M)
for y in range(16):
    for x in range(16):
        if (x,y) not in body and any((x+dx,y+dy) in body for dx,dy in ((1,0),(-1,0),(0,1),(0,-1))):
            out.putpixel((x,y),O)
for y in range(16):
    for x in range(16):
        p=spy.getpixel((x,y))
        if p[3]: out.putpixel((x,y),p)
out.resize((512,512),Image.NEAREST).save('icon.png')
out.resize((128,128),Image.NEAREST).save('src/main/resources/bthtweaks_logo.png')
