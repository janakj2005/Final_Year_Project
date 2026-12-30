export function BrandLogo({ size = 42, className = "", showGlow = true }) {
  return (
    <div
      className={`brand-logo-wrapper ${className}`}
      style={{
        width: `${size}px`,
        height: `${size}px`,
        position: "relative",
        display: "inline-flex",
        alignItems: "center",
        justifyContent: "center",
        flexShrink: 0,
      }}
    >
      <svg
        width={size}
        height={size}
        viewBox="0 0 100 100"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        style={{
          filter: showGlow ? "drop-shadow(0px 4px 12px rgba(79, 70, 229, 0.35))" : "none",
          transition: "transform 0.2s ease, filter 0.2s ease",
        }}
      >
        <defs>
          {/* Main Background Gradient */}
          <linearGradient id="bgGrad" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" stopColor="#4f46e5" />
            <stop offset="50%" stopColor="#2563eb" />
            <stop offset="100%" stopColor="#06b6d4" />
          </linearGradient>

          {/* Heartbeat & Cross Gradient */}
          <linearGradient id="symbolGrad" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" stopColor="#ffffff" />
            <stop offset="100%" stopColor="#e0e7ff" />
          </linearGradient>

          {/* Glow filter */}
          <filter id="innerGlow" x="-20%" y="-20%" width="140%" height="140%">
            <feGaussianBlur stdDeviation="3" result="blur" />
            <feComposite in="SourceGraphic" in2="blur" operator="over" />
          </filter>
        </defs>

        {/* Shield / Rounded Outer Hexagon / Shield Shape */}
        <rect
          x="6"
          y="6"
          width="88"
          height="88"
          rx="26"
          fill="url(#bgGrad)"
        />

        {/* Subtle Inner Border Ring */}
        <rect
          x="8"
          y="8"
          width="84"
          height="84"
          rx="24"
          stroke="rgba(255, 255, 255, 0.25)"
          strokeWidth="2"
          fill="none"
        />

        {/* Medical Cross Graphic with Smooth Rounded Caps */}
        {/* Vertical Bar of Cross */}
        <rect
          x="44"
          y="22"
          width="12"
          height="56"
          rx="6"
          fill="url(#symbolGrad)"
          opacity="0.95"
        />

        {/* Horizontal Bar of Cross */}
        <rect
          x="22"
          y="44"
          width="56"
          height="12"
          rx="6"
          fill="url(#symbolGrad)"
          opacity="0.95"
        />

        {/* ECG Heartbeat Vital Pulse Waveform overlaid dynamically */}
        <path
          d="M18 50 L34 50 L42 34 L50 66 L58 40 L64 54 L68 50 L82 50"
          stroke="#38bdf8"
          strokeWidth="3.5"
          strokeLinecap="round"
          strokeLinejoin="round"
          style={{
            filter: "drop-shadow(0px 0px 4px rgba(56, 189, 248, 0.9))",
          }}
        />

        {/* Core Vital Energy Sparkle */}
        <circle cx="50" cy="50" r="3" fill="#ffffff" />
      </svg>
    </div>
  );
}

export default BrandLogo;
