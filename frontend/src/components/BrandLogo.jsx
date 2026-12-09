export default function BrandLogo({ compact = false, tagline = false, className = '' }) {
  return (
    <span className={`brand-lockup${compact ? ' brand-lockup-compact' : ''}${className ? ` ${className}` : ''}`}>
      <span className="brand-symbol-wrap">
        <img className="brand-symbol" src="/brand/veyora-monogram.svg" alt="" aria-hidden="true" />
      </span>
      <span className="brand-word-group">
        <span className="brand-wordmark">VEYORA<span className="brand-wordmark-period">.</span></span>
        {tagline && <span className="brand-tagline">Designed for your everyday.</span>}
      </span>
    </span>
  );
}
