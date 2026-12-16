import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

const steps = [
  { number: "01", title: "Choose your service", text: "Explore what we offer and find the session that fits." },
  { number: "02", title: "Pick a time", text: "See real availability and choose a time that works for you." },
  { number: "03", title: "You're booked", text: "Get a clear confirmation and manage your appointment anytime." },
];

export default function Home() {
  const { user, isAdmin } = useAuth();
  const destination = user ? (isAdmin ? "/admin" : "/dashboard") : "/services";

  return (
    <>
      <section className="hero-section">
        <div className="hero-copy">
          <span className="eyebrow"><span className="eyebrow-dot" /> A little more time for what matters</span>
          <h1>Good things happen when <span>time is yours.</span></h1>
          <p>Find a service, choose a time, and make space in your day. Booking your next appointment is refreshingly simple.</p>
          <div className="hero-actions">
            <Link className="button button-primary button-large" to={destination}>
              {user && isAdmin ? "Open dashboard" : "Explore services"} <span aria-hidden="true">→</span>
            </Link>
            {!user && <Link className="button button-quiet button-large" to="/admin/login">Administrator</Link>}
          </div>
          <div className="hero-note">
            <span className="avatar-stack" aria-hidden="true"><i>J</i><i>A</i><i>M</i></span>
            <span><strong>Easy to book.</strong> Easy to keep your day moving.</span>
          </div>
        </div>
        <div className="hero-visual" aria-label="Illustration of an appointment confirmation">
          <div className="visual-orbit orbit-one" />
          <div className="visual-orbit orbit-two" />
          <div className="hero-card">
            <div className="hero-card-top">
              <span className="calendar-icon">✳</span>
              <span className="mini-status"><span /> confirmed</span>
            </div>
            <span className="card-overline">YOUR NEXT MOMENT</span>
            <h2>A good day starts here.</h2>
            <div className="hero-appointment">
              <div className="date-tile"><b>✦</b><span>YOU</span></div>
              <div><strong>Your next appointment</strong><span>Choose a time that suits you</span></div>
            </div>
            <div className="progress-line"><span /></div>
            <div className="hero-card-footer"><span>Appointment ready</span><span>✓</span></div>
          </div>
          <div className="floating-note"><span className="sparkle">✦</span> Your time, thoughtfully booked</div>
        </div>
      </section>

      <section className="trust-strip">
        <span>MADE FOR YOUR EVERYDAY</span>
        <div><span>◷</span> Real-time availability</div>
        <div><span>✦</span> Simple booking</div>
        <div><span>⌂</span> Your appointments, together</div>
      </section>

      <section className="steps-section">
        <div className="section-heading">
          <span className="eyebrow">A BETTER WAY TO BOOK</span>
          <h2>Three small steps.<br /><span>One less thing to think about.</span></h2>
        </div>
        <div className="steps-grid">
          {steps.map((step) => (
            <article className="step-card" key={step.number}>
              <span className="step-number">{step.number}</span>
              <div className="step-rule" />
              <h3>{step.title}</h3>
              <p>{step.text}</p>
            </article>
          ))}
        </div>
        <div className="bottom-cta">
          <div><span className="eyebrow">START WITH A SERVICE</span><h2>Your next appointment is a few clicks away.</h2></div>
          <Link className="button button-dark button-large" to="/services">Browse services <span aria-hidden="true">→</span></Link>
        </div>
      </section>
    </>
  );
}
