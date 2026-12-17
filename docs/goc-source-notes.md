# GOC source notes

The implementation separates source terminology from real-world construction details.
The following public SCP Wiki texts were used as the basis for names and functional categories:

- [GOC Hub Page](https://scp-wiki.wikidot.com/goc-hub-page)
- [Excerpts from PHYSICS Division Field Manual 1: Operative's Handbook](https://scp-wiki.wikidot.com/goc-supplemental-basic-guide)
- [Excerpts from PHYSICS Division Field Manual 2: Equipment and Gear](https://scp-wiki.wikidot.com/goc-supplemental-equipment)
- [Ultra-Heavy Engagement Chassis tale sequence](https://scp-wiki.wikidot.com/goc-tale-sequence-uhec)

## Canonical or well-established concepts represented

- Mk VII Standard Field Dress / Black Suit
- Mk IV Infiltration Uniform / Grey Suit
- Mk II Combat Garment / White Suit
- Mk III Ultra-Heavy Engagement Chassis / Orange Suit
- Mk IV Sub Aquatic-Low Pressure Environment Suit / Blue Suit
- VERITAS Vital Energy Radiation Imaging Tactical Awareness System
- OCULUS vision enhancement
- Banshee cognitohazard system
- Roomsweeper White Suit directional device
- Firestorm U-HEC directional explosive
- Inertial Nullifier
- Ram-Air Parachute
- GOC orbital strike controller (fictional)
- Nuclear-core plasma beam (fictional)

## Destructive effects

The orbital and plasma items are fictional, limited game mechanics:

- Orbital strike: 48-block targeting range, removes blocks in a 32-block
  radius sphere around the impact point, and preserves bedrock.
- Orbital target terminal: placing and right-clicking the terminal stores its
  coordinates as the player's orbital strike destination.
- Terminal control screen: X/Y/Z coordinates can be adjusted and an orbital
  strike can be armed or cancelled. Armed strikes detonate after a five-second
  countdown.
- Plasma beam: removes blocks along a 36-block line and creates a 10-block
  spherical splash area at impacted targets.

## Implementation policy

No real protective ratings, ammunition specifications, explosive schematics,
manufacturing methods, or operational deployment instructions are included.
Items use Minecraft-only abstract effects and cooldowns.
