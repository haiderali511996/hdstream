import { useState } from 'react'
import { initials, toneFor } from '../lib/color'
import type { Channel } from '../lib/types'

/** Channel logo, or a coloured monogram when there is none or it fails to load. */
export function ChannelMark({ channel, size = 44 }: { channel: Channel; size?: number }) {
  const [broken, setBroken] = useState(false)
  const tone = toneFor(channel.name)
  return (
    <span
      className="mark"
      style={{ width: size, height: size, ['--tone' as string]: tone, fontSize: size * 0.38 }}
      aria-hidden
    >
      {channel.logo && !broken ? (
        <img src={channel.logo} alt="" loading="lazy" onError={() => setBroken(true)} />
      ) : (
        initials(channel.name)
      )}
    </span>
  )
}
