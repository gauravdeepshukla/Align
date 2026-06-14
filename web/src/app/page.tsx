"use client";

import React, { useState } from 'react';

export default function Home() {
  const [email, setEmail] = useState('');
  const [role, setRole] = useState('Professional');
  const [isSubmitted, setIsSubmitted] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  
  // FAQs State
  const [activeFaq, setActiveFaq] = useState<number | null>(null);

  const handleSubmitWaitlist = (e: React.FormEvent) => {
    e.preventDefault();
    if (!email || !email.includes('@')) {
      alert("Please enter a valid email address.");
      return;
    }
    setSubmitting(true);
    setTimeout(() => {
      setSubmitting(false);
      setIsSubmitted(true);
      setEmail('');
    }, 1200);
  };

  const toggleFaq = (index: number) => {
    setActiveFaq(activeFaq === index ? null : index);
  };

  const faqs = [
    {
      q: "What makes Align different from standard networks like LinkedIn?",
      a: "Align is designed without the noise. There are no infinite scrolled feeds of self-promoting posts, no influencer spam, and no professional clutter. Align limits daily profiles/cards to prevent fatigue, focusing entirely on high-conviction connections and mutual consent through swiping mechanisms."
    },
    {
      q: "How does the AI matchmaking compatibility score work?",
      a: "Our deep engine analyzes professional alignment across direct craft indexes, portfolio files, previous milestones, and core systems, providing a personalized Match Score (e.g., 94% Match) for both candidate opportunities and companies."
    },
    {
      q: "Is Align free for professionals?",
      a: "Yes! Align is free for core professional swiping, chatting with matches, and custom resume uploads. An optional Align Pro subscription is available for power users seeking premium matching boosts and detailed resume insights."
    },
    {
      q: "Can recruiters list job opportunities directly?",
      a: "Absolutely. Recruiters can register corporate profiles, list direct jobs, and receive candidates who match their exact high-conviction craft requirements. This bypasses typical resume screening queues."
    }
  ];

  return (
    <div className="min-h-screen bg-background text-textPrimary selection:bg-primary selection:text-background flex flex-col font-sans">
      {/* HEADER / NAVIGATION */}
      <header className="sticky top-0 bg-background/80 backdrop-blur-md border-b border-surface/50 z-50">
        <div className="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
          <div className="flex items-center space-x-3">
            <span className="text-2xl font-black tracking-widest text-[#C3FF2E]">ALIGN</span>
            <span className="text-[10px] bg-surface border border-primary/20 text-[#C3FF2E] font-mono px-2 py-0.5 rounded-full">PRO</span>
          </div>
          <nav className="hidden md:flex space-x-8 text-sm font-semibold tracking-wide text-textSecondary uppercase">
            <a href="#about" className="hover:text-primary transition-colors">What is Align</a>
            <a href="#how-it-works" className="hover:text-primary transition-colors">How it works</a>
            <a href="#segments" className="hover:text-primary transition-colors">Who is it for</a>
            <a href="#faq" className="hover:text-primary transition-colors">FAQ</a>
          </nav>
          <a href="#waitlist" className="bg-primary text-background hover:opacity-90 font-bold px-5 py-2 rounded-lg text-sm transition-opacity glow-primary uppercase tracking-wider">
            Join Waitlist
          </a>
        </div>
      </header>

      {/* HERO SECTION */}
      <section className="relative py-20 px-6 max-w-7xl mx-auto flex flex-col items-center justify-center text-center overflow-hidden min-h-[85vh]">
        <div className="absolute top-1/4 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[500px] h-[500px] bg-[#C3FF2E]/10 rounded-full blur-[120px] pointer-events-none -z-10"></div>
        
        <span className="text-primary font-mono text-xs tracking-[0.3em] font-semibold uppercase mb-4 border border-primary/30 px-3 py-1 rounded-full bg-primary/5">
          Eliminating professional swipe fatigue
        </span>
        
        <h1 className="text-4xl sm:text-6xl md:text-7xl font-extrabold tracking-tight mb-6 max-w-4xl text-gradient leading-[1.1]">
          Professional Connection, <span className="text-primary">Perfectly Aligned.</span>
        </h1>
        
        <p className="text-textSecondary text-lg sm:text-xl max-w-2xl mb-12 font-medium leading-relaxed">
          Skip the infinite feed spam. Align connects matchable experts, talent, and recruiters through intuitive card swiping, companion AI icebreakers, and high-conviction job matching.
        </p>

        {/* Action Buttons */}
        <div className="flex flex-col sm:flex-row items-center justify-center gap-4 sm:gap-6 mb-16 w-full max-w-lg">
          <button 
            type="button"
            onClick={() => {
              const el = document.getElementById('waitlist');
              el?.scrollIntoView({ behavior: 'smooth' });
            }}
            className="w-full sm:w-auto bg-[#C3FF2E] text-background hover:bg-[#b0f020] font-black px-8 py-4 rounded-xl text-md transition-all shadow-lg shadow-primary/20 flex items-center justify-center space-x-2 tracking-wider"
          >
            <span>DOWNLOAD ANDROID APP</span>
            <span className="text-xs bg-background/10 text-background px-1.5 py-0.5 rounded ml-2 font-mono font-bold">APK</span>
          </button>
          
          <div className="relative group w-full sm:w-auto">
            <div className="absolute -inset-0.5 bg-gradient-to-r from-accent to-primary rounded-xl blur opacity-30 group-hover:opacity-50 transition duration-1000"></div>
            <button 
              type="button"
              className="relative w-full sm:w-auto bg-surface text-textSecondary cursor-not-allowed font-bold px-8 py-4 rounded-xl text-md border border-surface flex items-center justify-center space-x-2 whitespace-nowrap"
              title="iOS App Store build coming soon!"
            >
              <span>App Store Coming Soon</span>
              <span className="text-[10px] text-accent font-semibold">Beta</span>
            </button>
          </div>
        </div>

        {/* HERO GRAPHIC: Mobile App UI Cards Mock */}
        <div className="w-full max-w-4xl mt-4 px-4">
          <div className="bg-surface/50 border border-surface rounded-2xl p-4 sm:p-8 backdrop-blur-sm shadow-2xl relative">
            <div className="absolute top-4 left-4 flex space-x-1.5">
              <span className="w-2.5 h-2.5 rounded-full bg-red-500/60 inline-block"></span>
              <span className="w-2.5 h-2.5 rounded-full bg-yellow-500/60 inline-block"></span>
              <span className="w-2.5 h-2.5 rounded-full bg-green-500/60 inline-block"></span>
            </div>
            
            <div className="grid grid-cols-1 md:grid-cols-2 gap-8 pt-6">
              {/* Card 1: Companion UI */}
              <div className="bg-background rounded-2xl border border-primary/25 p-6 text-left transform md:-rotate-1 hover:rotate-0 transition-transform duration-300">
                <div className="flex justify-between items-start mb-4">
                  <div>
                    <h3 className="text-lg font-bold text-textPrimary">Maya Lin</h3>
                    <p className="text-xs text-textSecondary font-mono uppercase mt-0.5">FinTech / Payment Architecture</p>
                  </div>
                  <span className="bg-[#C3FF2E]/10 border border-[#C3FF2E]/30 text-white font-mono text-xs px-2.5 py-1 rounded-full font-bold">
                    94% MATCH
                  </span>
                </div>
                <p className="text-sm text-textSecondary mb-4 leading-relaxed">
                  "Building micro-SaaS and mobile products without any fluff. Passionate about Kotlin Multiplatform and lean MVP models. Ex-Razorpay."
                </p>
                <div className="border-t border-surface/50 pt-3 flex items-center space-x-2 text-xs">
                  <span className="bg-surface text-textPrimary px-2 py-1 rounded">Kotlin</span>
                  <span className="bg-surface text-textPrimary px-2 py-1 rounded">Compose</span>
                  <span className="bg-surface text-textPrimary px-2 py-1 rounded">Payments</span>
                </div>
                <div className="mt-5 flex items-center space-x-3 text-xs bg-surface/40 p-2.5 rounded-lg border border-surface/50">
                  <span className="text-[#C3FF2E] font-bold">AI Companion Prompt:</span>
                  <p className="text-textSecondary truncate">"Maya, what kind of load metrics are you presently architecting for?"</p>
                </div>
              </div>

              {/* Card 2: Recruiter / Job Card */}
              <div className="bg-background rounded-2xl border border-[#00E5FF]/20 p-6 text-left transform md:rotate-1 hover:rotate-0 transition-transform duration-300">
                <div className="flex justify-between items-start mb-4">
                  <div>
                    <h3 className="text-lg font-bold text-textPrimary">Termina SDK Lead</h3>
                    <p className="text-xs text-[#00E5FF] font-mono uppercase mt-0.5">Stripe • Remote</p>
                  </div>
                  <span className="bg-primary/20 text-[#C3FF2E] font-mono text-xs px-2.5 py-1 rounded-full font-bold">
                    $180k - $240k
                  </span>
                </div>
                <p className="text-sm text-textSecondary mb-4 leading-relaxed">
                  "Lead the architecture for next-generation terminal SDKs. Collaborate with our core payments optimization engines globally."
                </p>
                <div className="mt-5 bg-gradient-to-r from-emerald/15 to-emerald/5 border border-emerald/30 p-3 rounded-xl flex items-center space-x-2 text-xs text-emerald">
                  <span>✔</span>
                  <span className="font-semibold uppercase tracking-wider">APPLIED SUCCESSFULLY</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* SECTION: WHAT IS ALIGN */}
      <section id="about" className="py-24 bg-surface/30 border-y border-surface/40">
        <div className="max-w-7xl mx-auto px-6">
          <div className="text-center mb-16">
            <span className="text-primary font-mono text-xs tracking-[0.2em] uppercase">Why Align Matters</span>
            <h2 className="text-3xl sm:text-5xl font-extrabold tracking-tight mt-2 text-gradient">
              A Direct Path to Real Opportunities.
            </h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
            <div className="bg-surface/50 border border-surface p-8 rounded-2xl hover:border-primary/20 transition-all duration-300">
              <div className="w-12 h-12 rounded-xl bg-primary/10 border border-primary/20 flex items-center justify-center text-primary font-bold text-lg mb-6">
                ⚡
              </div>
              <h3 className="text-xl font-bold mb-3 text-textPrimary">Consented Matching</h3>
              <p className="text-textSecondary text-sm leading-relaxed">
                Connect only when both parties expressed mutual professional interest. No outbound cold spam or random pitches. High focus.
              </p>
            </div>

            <div className="bg-surface/50 border border-surface p-8 rounded-2xl hover:border-primary/20 transition-all duration-300">
              <div className="w-12 h-12 rounded-xl bg-[#00E5FF]/10 border border-[#00E5FF]/20 flex items-center justify-center text-[#00E5FF] font-bold text-lg mb-6">
                🤖
              </div>
              <h3 className="text-xl font-bold mb-3 text-textPrimary">AI Icebreakers</h3>
              <p className="text-textSecondary text-sm leading-relaxed">
                Receive context-aware, hyper-personalized prompts to skip the generic "hey, let's connect" and trigger deep, meaningful debates.
              </p>
            </div>

            <div className="bg-surface/50 border border-surface p-8 rounded-2xl hover:border-primary/20 transition-all duration-300">
              <div className="w-12 h-12 rounded-xl bg-emerald/10 border border-emerald/20 flex items-center justify-center text-emerald font-bold text-lg mb-6">
                🛡
              </div>
              <h3 className="text-xl font-bold mb-3 text-textPrimary">Clutter-Free Model</h3>
              <p className="text-textSecondary text-sm leading-relaxed">
                By setting limits on profile cards shown, Align ends traditional LinkedIn swipe, like, and outbound subscription bloating.
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* SECTION: HOW IT WORKS */}
      <section id="how-it-works" className="py-24 max-w-7xl mx-auto px-6">
        <div className="text-center mb-16">
          <span className="text-primary font-mono text-xs tracking-[0.2em] uppercase">User Journey</span>
          <h2 className="text-3xl sm:text-5xl font-extrabold tracking-tight mt-2 text-gradient">
            Four Steps to Mutual Alignment.
          </h2>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-8">
          {[
            { step: "01", title: "Complete Profile & Upload", desc: "Build your expert developer card. Attach your customized resume files or portfolio URLs securely to cloud storage." },
            { step: "02", title: "Card Swipe Check", desc: "Browse hand-picked professional profiles matched with your tech stack. Swipe Right to show interest, Left to pass safely." },
            { step: "03", title: "Review AI Prompt Matches", desc: "Gain deep integrations! Use Gemini-suggested professional conversation starters instantly once mutual matching triggers." },
            { step: "04", title: "Apply & Hire Direct", desc: "Browse actual matching job opportunities with clean salary transparency, and click 'Apply Directly' to skip standard pipelines." }
          ].map((item, index) => (
            <div key={index} className="relative bg-surface p-6 rounded-2xl border border-surface/70 hover:border-[#C3FF2E]/10 transition-colors">
              <span className="text-[#C3FF2E] font-mono font-bold text-xs tracking-widest">{item.step}</span>
              <h3 className="text-lg font-bold text-textPrimary mt-2 mb-3">{item.title}</h3>
              <p className="text-textSecondary text-xs leading-relaxed">{item.desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* SECTION: FOR PROFESSIONALS & RECRUITERS */}
      <section id="segments" className="py-24 bg-surface/20 border-t border-surface/30">
        <div className="max-w-7xl mx-auto px-6">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-12">
            {/* For Professionals */}
            <div className="bg-surface/40 p-8 rounded-2xl border border-surface flex flex-col justify-between">
              <div>
                <span className="text-primary font-mono text-xs font-bold tracking-widest uppercase mb-2 block">FOR DEV EXPERTS</span>
                <h3 className="text-2xl sm:text-3xl font-extrabold text-textPrimary mb-4">Elevate your craft, without the fatigue.</h3>
                <p className="text-textSecondary text-sm leading-relaxed mb-6">
                  Say goodbye to matching with dozens of generic automated recruiter bots daily. Our platform establishes strong constraints: profiles are limited. You can display custom badges, upload resumes, receive secure matched referrals, and apply directly to matching startups.
                </p>
                <ul className="space-y-3 mb-8">
                  {["High-conviction peer networking", "Verified resume indexing (PDF upload)", "Interactive skill endorsements", "Proactive direct match chat windows"].map((benefit, i) => (
                    <li key={i} className="flex items-center space-x-2 text-xs text-textSecondary">
                      <span className="text-primary font-bold">✔</span>
                      <span>{benefit}</span>
                    </li>
                  ))}
                </ul>
              </div>
              <a href="#waitlist" className="text-[#C3FF2E] hover:underline font-bold text-sm flex items-center space-x-1.5 uppercase tracking-wide">
                <span>REGISTER AS CANDIDATE</span>
                <span>→</span>
              </a>
            </div>

            {/* For Recruiters */}
            <div className="bg-surface/40 p-8 rounded-2xl border border-surface flex flex-col justify-between">
              <div>
                <span className="text-accent font-mono text-xs font-bold tracking-widest uppercase mb-2 block">FOR RECRUITING & CORP</span>
                <h3 className="text-2xl sm:text-3xl font-extrabold text-textPrimary mb-4">Connect directly with active builders.</h3>
                <p className="text-textSecondary text-sm leading-relaxed mb-6">
                  Access direct engineering talent with granular precision. View their complete profiles, system experience, and match compatibility scores. Review verified resumes uploaded on storage and message candidates who are genuinely aligned with your technical index.
                </p>
                <ul className="space-y-3 mb-8">
                  {["Post custom vacancies and salaries", "Direct high-percent Match Scoring", "Bypass spam cold-email filters", "Pre-qualified candidate leads"].map((benefit, i) => (
                    <li key={i} className="flex items-center space-x-2 text-xs text-textSecondary">
                      <span className="text-accent font-bold">✔</span>
                      <span>{benefit}</span>
                    </li>
                  ))}
                </ul>
              </div>
              <a href="#waitlist" className="text-accent hover:underline font-bold text-sm flex items-center space-x-1.5 uppercase tracking-wide">
                <span>REGISTER AS EMPLOYER</span>
                <span>→</span>
              </a>
            </div>
          </div>
        </div>
      </section>

      {/* SECTION: SCREENSHOTS / MOBILE EXPERIENCE WALKTHROUGH */}
      <section className="py-24 max-w-7xl mx-auto px-6 text-center">
        <span className="text-primary font-mono text-xs tracking-[0.2em] uppercase">Visual Sneak-Peek</span>
        <h2 className="text-3xl sm:text-5xl font-extrabold mt-2 mb-16 text-gradient">
          Crafted with Extreme Visual Rigor.
        </h2>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          {/* Card / Screen 1 */}
          <div className="bg-surface/50 border border-surface/80 rounded-2xl p-6 text-left hover:border-[#C3FF2E]/30 transition-all">
            <span className="text-xs text-primary font-mono uppercase tracking-widest block mb-1">01. Discovery Swiper</span>
            <h4 className="text-lg font-bold text-textPrimary mb-3">Symmetric Card Deck</h4>
            <p className="text-textSecondary text-xs leading-relaxed mb-6">
              Our main page presents unified visual cards. Swipe Right leads to instant real-time sync with candidate Firestore entries.
            </p>
            <div className="bg-background rounded-xl p-4 border border-surface text-xs font-mono text-textSecondary select-none">
              <span className="text-primary font-semibold">Swipe Status:</span> Pending<br/>
              <span className="text-primary font-semibold">Remaining Profiles:</span> 5 Today<br/>
              <span className="text-primary font-semibold">Active Filter:</span> Kotlin Compose
            </div>
          </div>

          {/* Card / Screen 2 */}
          <div className="bg-surface/50 border border-surface/80 rounded-2xl p-6 text-left hover:border-primary/30 transition-all">
            <span className="text-xs text-[#00E5FF] font-mono uppercase tracking-widest block mb-1">02. Chat Conversations</span>
            <h4 className="text-lg font-bold text-textPrimary mb-3">AI Context Icebreakers</h4>
            <p className="text-textSecondary text-xs leading-relaxed mb-6">
              Chat threads provide real-time updates of messages and suggest automated dialog cards with zero professional clutter.
            </p>
            <div className="bg-background rounded-xl p-4 border border-surface text-xs font-mono text-textSecondary select-none">
              <span className="text-accent font-semibold">Match:</span> Connected ✔<br/>
              <span className="text-accent font-semibold">FCM Sync status:</span> Online<br/>
              <span className="text-accent font-semibold">Unread:</span> 0 Messages
            </div>
          </div>

          {/* Card / Screen 3 */}
          <div className="bg-surface/50 border border-surface/80 rounded-2xl p-6 text-left hover:border-emerald/30 transition-all">
            <span className="text-xs text-emerald font-mono uppercase tracking-widest block mb-1">03. High-Conviction Jobs</span>
            <h4 className="text-lg font-bold text-textPrimary mb-3">Applied Direct Tracking</h4>
            <p className="text-textSecondary text-xs leading-relaxed mb-6">
              Apply directly to positions with transparent salary rates. Tracks metrics automatically with Firebase Analytics.
            </p>
            <div className="bg-background rounded-xl p-4 border border-surface text-xs font-mono text-textSecondary select-none">
              <span className="text-emerald font-semibold">Job State:</span> Tracked Applied<br/>
              <span className="text-emerald font-semibold">Crashlytics status:</span> Globally Mounted<br/>
              <span className="text-emerald font-semibold">Analytics Event:</span> job_applied
            </div>
          </div>
        </div>
      </section>

      {/* SECTION: FAQ ACCORDION */}
      <section id="faq" className="py-24 bg-surface/30 border-y border-surface/40">
        <div className="max-w-4xl mx-auto px-6">
          <div className="text-center mb-16">
            <span className="text-primary font-mono text-xs tracking-[0.2em] uppercase">FAQS</span>
            <h2 className="text-3xl sm:text-4xl font-extrabold mt-2 text-gradient">
              Frequently Asked Questions
            </h2>
          </div>

          <div className="space-y-4">
            {faqs.map((faq, index) => (
              <div key={index} className="bg-surface/50 border border-surface rounded-xl overflow-hidden">
                <button
                  type="button"
                  onClick={() => toggleFaq(index)}
                  className="w-full px-6 py-5 text-left flex justify-between items-center hover:bg-surface/70 transition-colors"
                >
                  <span className="font-bold text-textPrimary text-sm sm:text-base">{faq.q}</span>
                  <span className="text-primary font-bold text-lg select-none">
                    {activeFaq === index ? "−" : "+"}
                  </span>
                </button>
                {activeFaq === index && (
                  <div className="px-6 pb-5 text-xs sm:text-sm text-textSecondary leading-relaxed border-t border-surface/30 pt-4">
                    {faq.a}
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* SECTION: WAITLIST FORM */}
      <section id="waitlist" className="py-24 max-w-4xl mx-auto px-6 text-center">
        <span className="text-primary font-mono text-xs tracking-[0.2em] uppercase">Join the Movement</span>
        <h2 className="text-3xl sm:text-5xl font-extrabold mt-2 mb-4 text-gradient">
          Get Early Access to Align.
        </h2>
        <p className="text-textSecondary text-sm max-w-xl mx-auto mb-12">
          Reserve your username and secure premium beta slots. We limit professional onboarding tiers to ensure balanced, high-conviction matches.
        </p>

        {isSubmitted ? (
          <div className="bg-surface border border-primary/20 p-8 rounded-2xl max-w-md mx-auto text-center transform scale-100 transition-all">
            <div className="w-12 h-12 bg-primary/10 rounded-full flex items-center justify-center text-primary mx-auto mb-4 text-xl">
              ✔
            </div>
            <h3 className="text-xl font-bold text-textPrimary mb-2">Welcome to the Waitlist!</h3>
            <p className="text-textSecondary text-xs leading-relaxed mb-4">
              We received your application for priority entry as a <span className="text-primary font-bold">{role}</span>. Verification lines will expand shortly!
            </p>
            <button 
              type="button" 
              onClick={() => setIsSubmitted(false)}
              className="text-[#C3FF2E] hover:underline font-semibold font-mono text-xs uppercase"
            >
              Submit Another Email
            </button>
          </div>
        ) : (
          <form onSubmit={handleSubmitWaitlist} className="bg-surface/50 border border-surface p-6 sm:p-8 rounded-2xl max-w-lg mx-auto text-left shadow-xl">
            <div className="mb-6">
              <label className="block text-xs font-mono uppercase tracking-widest text-[#C3FF2E] mb-2 font-bold">
                I am registering as:
              </label>
              <div className="grid grid-cols-2 gap-4">
                <button
                  type="button"
                  onClick={() => setRole('Professional')}
                  className={`py-3 rounded-lg border text-xs sm:text-sm font-bold uppercase tracking-wider transition-all ${
                    role === 'Professional'
                      ? 'bg-primary text-background border-primary'
                      : 'bg-background text-textSecondary border-surface hover:text-textPrimary'
                  }`}
                >
                  💻 Developer
                </button>
                <button
                  type="button"
                  onClick={() => setRole('Recruiter')}
                  className={`py-3 rounded-lg border text-xs sm:text-sm font-bold uppercase tracking-wider transition-all ${
                    role === 'Recruiter'
                      ? 'bg-primary text-background border-primary'
                      : 'bg-background text-textSecondary border-surface hover:text-textPrimary'
                  }`}
                >
                  🤝 Employer
                </button>
              </div>
            </div>

            <div className="mb-6">
              <label className="block text-xs font-mono uppercase tracking-widest text-[#C3FF2E] mb-2 font-bold">
                Email Address
              </label>
              <input
                type="email"
                required
                placeholder="you@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="w-full bg-background border border-surface focus:border-primary px-4 py-3 rounded-lg font-mono text-xs sm:text-sm text-textPrimary outline-none transition-colors"
              />
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="w-full bg-[#C3FF2E] text-background hover:bg-[#b0f020] font-black py-4 rounded-lg text-xs sm:text-sm uppercase tracking-widest transition-all glow-primary flex items-center justify-center space-x-2"
            >
              {submitting ? (
                <span className="animate-pulse">PROCESSING APPOINTMENT...</span>
              ) : (
                <span>SECURE PRIORITY PASS</span>
              )}
            </button>
          </form>
        )}
      </section>

      {/* FOOTER */}
      <footer className="mt-auto border-t border-surface/50 bg-[#0A0A0B] py-12 px-6">
        <div className="max-w-7xl mx-auto flex flex-col md:flex-row items-center justify-between gap-6">
          <div className="text-center md:text-left">
            <span className="text-xl font-black tracking-widest text-primary block mb-1">ALIGN</span>
            <p className="text-textSecondary text-[11px] font-mono">Precision Professional Concurrence Engine.</p>
          </div>
          <div className="flex space-x-6 text-xs text-textSecondary">
            <span className="hover:text-primary cursor-pointer transition-colors">Privacy Policy</span>
            <span>•</span>
            <span className="hover:text-primary cursor-pointer transition-colors">Terms of Service</span>
            <span>•</span>
            <span className="hover:text-primary cursor-pointer transition-colors">Contact Support</span>
          </div>
          <p className="text-[10px] text-textSecondary font-mono">&copy; 2026 Align. Careers Built on Mutual Context.</p>
        </div>
      </footer>
    </div>
  );
}
