export default function InlineError({ children, onRetry }) {
  if (!children) return null;
  return (
    <div className="inline-error" role="alert">
      <span>{children}</span>
      {onRetry && <button type="button" className="text-button" onClick={onRetry}>Try again</button>}
    </div>
  );
}
