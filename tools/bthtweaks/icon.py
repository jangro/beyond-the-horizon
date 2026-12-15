"""Makes the BTH Tweaks icon from the pack's nanobot soda bottle item texture, scaled up without
smoothing. Writes icon.png (512px, CurseForge) and the 128px in-game logo. Run from tools/bthtweaks."""
from PIL import Image

src = Image.open("../../kubejs/assets/bth/textures/item/nanobot_soda_bottle.png").convert("RGBA")
src.resize((512, 512), Image.NEAREST).save("icon.png")
src.resize((128, 128), Image.NEAREST).save("src/main/resources/bthtweaks_logo.png")
