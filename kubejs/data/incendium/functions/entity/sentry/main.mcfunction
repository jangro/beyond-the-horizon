# BTH: copy of Incendium 5.3.5 main.mcfunction with distance=..4 added to the "nearest" selector,
# and the lives particles only updated while a player is within 48 blocks.
# Without it, every sentry sorted every loaded blaze/marker on the server each tick, which
# lagged and crashed the server while Distant Horizons pregenerated the Nether.

# from: entity/mob/main
# @s: sentry

# Normal Particles
execute if entity @s[tag=!in.sentry_active] run particle minecraft:end_rod ~ ~0.85 ~ 0.2 0.15 0.05 0.02 1 force @a[distance=..40]
execute if entity @s[tag=in.sentry_active] run particle minecraft:electric_spark ~ ~0.85 ~ 0.1 0.25 0.1 0.15 1 normal @a[distance=..40]

# 5% of the time, start a ray to the nearest valid player
execute if entity @s[tag=in.sentry_active,predicate=incendium:random/5] positioned ~ ~1.4 ~ facing entity @p[distance=..40,tag=in.valid_player] eyes run function incendium:entity/sentry/ray/start_ray

# "Lives" Particles
execute if entity @a[distance=..48] anchored eyes positioned ^ ^ ^ as @e[type=marker,tag=in.sentry_life,limit=1,sort=nearest,distance=..4] run function incendium:entity/sentry/life
