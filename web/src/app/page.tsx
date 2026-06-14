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
    <div className="min-h-screen bg-white text-slate-900 selection:bg-blue-600 selection:text-white flex flex-col font-sans">
      
      {/* HEADER / NAVIGATION */}
      <header className="sticky top-0 bg-white/95 backdrop-blur-md border-b border-slate-100 z-50">
        <div className="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
          <div className="flex items-center space-x-3">
            <span className="text-xl font-bold tracking-tight text-slate-900 flex items-center">
              ALIGN <span className="ml-1 text-blue-600 font-extrabold">•</span>
            </span>
            <span className="text-[10px] bg-slate-50 border border-slate-200 text-blue-600 font-medium px-2 py-0.5 rounded-full">PRO</span>
          </div>
          
          <nav className="hidden md:flex space-x-8 text-sm font-medium tracking-wide text-slate-600">
            <a href="#about" className="hover:text-blue-600 transition-colors">What is Align</a>
            <a href="#how-it-works" className="hover:text-blue-600 transition-colors">How it works</a>
            <a href="#why-better" className="hover:text-blue-600 transition-colors">Why Align</a>
            <a href="#segments" className="hover:text-blue-600 transition-colors">Who is it for</a>
            <a href="#faq" className="hover:text-blue-600 transition-colors">FAQ</a>
          </nav>
          
          <a href="#waitlist" className="bg-blue-600 text-white hover:bg-blue-700 font-semibold px-5 py-2.5 rounded-lg text-sm transition-colors shadow-sm tracking-wide">
            Join Waitlist
          </a>
        </div>
      </header>

      {/* HERO SECTION */}
      <section className="relative py-28 px-6 max-w-7xl mx-auto flex flex-col items-center justify-center text-center min-h-[80vh]">
        <span className="text-blue-600 font-mono text-xs tracking-[0.2em] font-bold uppercase mb-6 border border-blue-100 px-4 py-1.5 rounded-full bg-blue-50/50">
          Eliminating professional swipe fatigue
        </span>
        
        <h1 className="text-4xl sm:text-6xl md:text-7xl font-extrabold tracking-tight mb-8 max-w-5xl text-slate-950 leading-[1.1]">
          Networking, Reimagined for the Modern Professional
        </h1>
        
        <p className="text-slate-600 text-lg sm:text-xl max-w-3xl mb-12 font-normal leading-relaxed">
          Skip the infinite feed spam. Align connects matchable experts, talent, and recruiters through intuitive card swiping, companion AI icebreakers, and high-conviction job matching.
        </p>

        {/* Action Buttons */}
        <div className="flex flex-col sm:flex-row items-center justify-center gap-4 sm:gap-6 mb-20 w-full max-w-lg">
          <button 
            type="button"
            onClick={() => {
              const el = document.getElementById('download');
              el?.scrollIntoView({ behavior: 'smooth' });
            }}
            className="w-full sm:w-auto bg-blue-600 text-white hover:bg-blue-700 font-semibold px-8 py-4 rounded-xl text-md transition-colors shadow-md flex items-center justify-center space-x-2 tracking-wide"
          >
            <span>DOWNLOAD ANDROID APP</span>
            <span className="text-xs bg-white/20 text-white px-2 py-0.5 rounded ml-2 font-mono font-bold">APK</span>
          </button>
          
          <button 
            type="button"
            onClick={() => {
              const el = document.getElementById('waitlist');
              el?.scrollIntoView({ behavior: 'smooth' });
            }}
            className="w-full sm:w-auto bg-white hover:bg-slate-50 text-slate-800 font-semibold px-8 py-4 rounded-xl text-md border border-slate-200 shadow-sm flex items-center justify-center space-x-2 whitespace-nowrap"
          >
            <span>App Store Coming Soon</span>
            <span className="text-[10px] bg-slate-100 text-slate-600 px-1.5 py-0.5 rounded font-mono">Beta</span>
          </button>
        </div>

        {/* SCREENSHOTS / PREVIEWS */}
        <div id="screenshots" className="w-full max-w-5xl mt-4 px-4">
          <div className="text-center mb-8">
            <span className="text-xs font-mono font-bold uppercase text-slate-400 tracking-wider">APPLICATIONS PREVIEW & HIGH CONVICTION DECKS</span>
          </div>
          
          <div className="bg-slate-50 border border-slate-100 rounded-2xl p-4 sm:p-8 shadow-sm relative">
            <div className="absolute top-4 left-4 flex space-x-1.5">
              <span className="w-2.5 h-2.5 rounded-full bg-slate-200 inline-block"></span>
              <span className="w-2.5 h-2.5 rounded-full bg-slate-200 inline-block"></span>
              <span className="w-2.5 h-2.5 rounded-full bg-slate-200 inline-block"></span>
            </div>
            
            <div className="grid grid-cols-1 md:grid-cols-2 gap-8 pt-6">
              {/* Screen 1: Candidate Card */}
              <div className="bg-white rounded-xl border border-slate-200 p-6 text-left shadow-sm">
                <div className="flex justify-between items-start mb-4">
                  <div>
                    <h3 className="text-lg font-bold text-slate-900">Maya Lin</h3>
                    <p className="text-xs text-slate-500 font-mono uppercase mt-0.5">FinTech / Payment Architecture</p>
                  </div>
                  <span className="bg-blue-50 border border-blue-100 text-blue-600 font-mono text-xs px-2.5 py-1 rounded-full font-bold">
                    94% MATCH
                  </span>
                </div>
                <p className="text-sm text-slate-600 mb-6 leading-relaxed">
                  "Building micro-SaaS and mobile products without any fluff. Passionate about Kotlin Multiplatform and lean MVP models. Ex-Razorpay."
                </p>
                <div className="border-t border-slate-100 pt-4 flex items-center space-x-2 text-xs">
                  <span className="bg-slate-50 text-slate-700 border border-slate-200 px-2 py-1 rounded">Kotlin</span>
                  <span className="bg-slate-50 text-slate-700 border border-slate-200 px-2 py-1 rounded">Compose</span>
                  <span className="bg-slate-50 text-slate-700 border border-slate-200 px-2 py-1 rounded">Payments</span>
                </div>
                <div className="mt-5 flex items-center space-x-3 text-xs bg-slate-50 p-2.5 rounded-lg border border-slate-100">
                  <span className="text-blue-600 font-bold">AI Companion Prompt:</span>
                  <p className="text-slate-600 truncate">"Maya, what kind of load metrics are you presently architecting for?"</p>
                </div>
              </div>

              {/* Screen 2: Job Vacancy Card */}
              <div className="bg-white rounded-xl border border-slate-200 p-6 text-left shadow-sm">
                <div className="flex justify-between items-start mb-4">
                  <div>
                    <h3 className="text-lg font-bold text-slate-900">Terminal SDK Lead</h3>
                    <p className="text-xs text-blue-600 font-mono uppercase mt-0.5">Stripe • Remote</p>
                  </div>
                  <span className="bg-emerald-50 border border-emerald-100 text-emerald-700 font-mono text-xs px-2.5 py-1 rounded-full font-bold">
                    $180k - $240k
                  </span>
                </div>
                <p className="text-sm text-slate-600 mb-6 leading-relaxed">
                  "Lead the architecture for next-generation terminal SDKs. Collaborate with our core payments optimization engines globally."
                </p>
                <div className="border-t border-slate-100 pt-4 flex items-center space-x-2 text-xs">
                  <span className="bg-slate-50 text-slate-700 border border-slate-200 px-2 py-1 rounded">Swift</span>
                  <span className="bg-slate-50 text-slate-700 border border-slate-200 px-2 py-1 rounded">Kotlin</span>
                  <span className="bg-slate-50 text-slate-700 border border-slate-200 px-2 py-1 rounded">CoreData</span>
                </div>
                <div className="mt-5 bg-emerald-50/50 border border-emerald-100 p-3 rounded-lg flex items-center space-x-2 text-xs text-emerald-800">
                  <span className="font-bold">✔ Applied Direct</span>
                  <span className="text-slate-400">|</span>
                  <span className="text-slate-500 truncate">Sent via priority channel</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* SECTION: WHAT IS ALIGN */}
      <section id="about" className="py-28 bg-slate-50 border-y border-slate-100">
        <div className="max-w-7xl mx-auto px-6">
          <div className="text-center mb-16">
            <span className="text-blue-600 font-mono text-xs tracking-[0.2em] font-bold uppercase">Why Align Matters</span>
            <h2 className="text-3xl sm:text-5xl font-extrabold tracking-tight mt-3 text-slate-900">
              A Direct Path to Real Opportunities.
            </h2>
            <p className="text-slate-500 text-md max-w-xl mx-auto mt-4 leading-relaxed">
              We stripped away the clutter, the post likes, and the self-promotion. Align is designed solely for direct recruitment and connection.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
            <div className="bg-white border border-slate-200 p-8 rounded-2xl hover:border-slate-300 transition-all duration-300 shadow-sm">
              <div className="w-12 h-12 rounded-xl bg-blue-50 border border-blue-100 flex items-center justify-center text-blue-600 font-bold text-lg mb-6">
                ⚡
              </div>
              <h3 className="text-xl font-bold mb-3 text-slate-900">Consented Matching</h3>
              <p className="text-slate-600 text-sm leading-relaxed">
                Connect only when both parties express mutual professional interest. Backed by symmetry, we eliminate outbound spam and cold pitches.
              </p>
            </div>

            <div className="bg-white border border-slate-200 p-8 rounded-2xl hover:border-slate-300 transition-all duration-300 shadow-sm">
              <div className="w-12 h-12 rounded-xl bg-blue-50 border border-blue-100 flex items-center justify-center text-blue-600 font-bold text-lg mb-6">
                🤖
              </div>
              <h3 className="text-xl font-bold mb-3 text-slate-900">AI Icebreakers</h3>
              <p className="text-slate-600 text-sm leading-relaxed">
                Receive context-aware, highly personalized prompts to skip the generic "hey, let's connect" and begin meaningful industry debates instantly.
              </p>
            </div>

            <div className="bg-white border border-slate-200 p-8 rounded-2xl hover:border-slate-300 transition-all duration-300 shadow-sm">
              <div className="w-12 h-12 rounded-xl bg-blue-50 border border-blue-100 flex items-center justify-center text-blue-600 font-bold text-lg mb-6">
                🛡
              </div>
              <h3 className="text-xl font-bold mb-3 text-slate-900">Clutter-Free Model</h3>
              <p className="text-slate-600 text-sm leading-relaxed">
                By setting strong limits on profile cards shown each day, Align ends traditional swipe fatigue and preserves high conviction response rates.
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* SECTION: HOW IT WORKS */}
      <section id="how-it-works" className="py-28 max-w-7xl mx-auto px-6">
        <div className="text-center mb-16">
          <span className="text-blue-600 font-mono text-xs tracking-[0.2em] font-bold uppercase">The Alignment Flow</span>
          <h2 className="text-3xl sm:text-5xl font-extrabold tracking-tight mt-3 text-slate-900">
            Four Steps to Mutual Alignment.
          </h2>
          <p className="text-slate-500 text-md max-w-xl mx-auto mt-4 leading-relaxed">
            Beautifully simple, focused, and secure. This is professional matching without traditional friction.
          </p>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-8">
          {[
            { step: "01", title: "Complete Profile & Upload", desc: "Build your expert candidate card. Attach your customized resume files or portfolio URLs securely in secondary storage." },
            { step: "02", title: "Card Swipe Check", desc: "Browse hand-picked professional profiles matching your exact tech stack. Swipe Right to show interest, Left to pass safely." },
            { step: "03", title: "AI Prompt Matches", desc: "Get deep context! Use suggested professional conversations immediately once mutual matching triggers." },
            { step: "04", title: "Apply & Hire Direct", desc: "Browse actual matching job opportunities with clean salary transparency, and click 'Apply' to skip recruiter queues." }
          ].map((item, index) => (
            <div key={index} className="relative bg-white p-8 rounded-2xl border border-slate-200 shadow-sm">
              <span className="text-blue-600 font-mono font-bold text-sm tracking-widest block mb-4">{item.step}</span>
              <h3 className="text-lg font-bold text-slate-900 mb-3">{item.title}</h3>
              <p className="text-slate-500 text-sm leading-relaxed">{item.desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Why Better than LinkedIn Table Section (Linear Style) */}
      <section id="why-better" className="py-28 bg-slate-50 border-y border-slate-100">
        <div className="max-w-5xl mx-auto px-6">
          <div className="text-center mb-16">
            <span className="text-blue-600 font-mono text-xs tracking-[0.2em] font-bold uppercase">The Comparison</span>
            <h2 className="text-3xl sm:text-4xl font-extrabold mt-3 text-slate-900">
              Why Align is Better Than LinkedIn
            </h2>
            <p className="text-slate-500 text-md max-w-lg mx-auto mt-3">
              We designed clean product limits to keep professionals and founders completely isolated from industrial feed spam.
            </p>
          </div>

          <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm">
            <div className="grid grid-cols-3 bg-slate-100 border-b border-slate-200 text-xs font-mono font-bold uppercase tracking-wider text-slate-600 px-6 py-4">
              <div>CRITERIA</div>
              <div>LINKEDIN</div>
              <div className="text-blue-600">ALIGN</div>
            </div>
            
            {[
              {
                criteria: "Your Daily Feed",
                linkedin: "Infinite spam of self-promoting posts, corporate hyperbole, and AI-generated noise.",
                align: "Zero newsfeeds. No posts. Dedicated candidate decks selected by real technical parameters."
              },
              {
                criteria: "Messaging",
                linkedin: "Industrial recruiter spam and cold outbound pitches crowding your unmonitored inbox.",
                align: "Two-way consented matching only. Conversations start with smart context-driven triggers."
              },
              {
                criteria: "Job Searching",
                linkedin: "Opaque salaries, multi-tier ghosting, and confusing third-party resume tracking portals.",
                align: "Upfront salary transparency, matching scores, and real-time direct checkout to standard databases."
              },
              {
                criteria: "System Metrics",
                linkedin: "Unverifiable system claims, padded skill endorse boxes, and heavy social validation noise.",
                align: "Integrated portfolio files, verified PDF resumes, and precise technical tags verified by founders."
              }
            ].map((row, i) => (
              <div key={i} className="grid grid-cols-3 border-b border-slate-100 text-xs sm:text-sm px-6 py-5 text-slate-600 items-start">
                <div className="font-semibold text-slate-900 uppercase tracking-tight text-xs">{row.criteria}</div>
                <div className="pr-4">{row.linkedin}</div>
                <div className="font-medium text-slate-900 pl-2 border-l-2 border-blue-500/30">{row.align}</div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* SECTION: FOR PROFESSIONALS & RECRUITERS */}
      <section id="segments" className="py-28 max-w-7xl mx-auto px-6">
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-12">
          {/* For Professionals */}
          <div className="bg-white p-10 rounded-2xl border border-slate-200 shadow-sm flex flex-col justify-between hover:border-slate-300 transition-colors">
            <div>
              <span className="text-blue-600 font-mono text-xs font-bold tracking-widest uppercase mb-3 block">FOR PROFESSIONALS</span>
              <h3 className="text-2xl sm:text-3xl font-extrabold text-slate-900 mb-4">Elevate your career deck, without standard fatigue.</h3>
              <p className="text-slate-600 text-sm leading-relaxed mb-6">
                Say goodbye to matching with dozens of generic automated recruiter bots daily. Our platform establishes strong constraints: profiles are limited. You can display custom badges, upload resumes, receive secure matched referrals, and apply directly to matching startups.
              </p>
              <ul className="space-y-3.5 mb-8">
                {["High-conviction peer networking", "Verified resume indexing (PDF upload)", "Interactive skill endorsements", "Proactive direct match chat windows"].map((benefit, i) => (
                  <li key={i} className="flex items-center space-x-3 text-xs text-slate-600">
                    <span className="text-blue-600 font-bold">✔</span>
                    <span>{benefit}</span>
                  </li>
                ))}
              </ul>
            </div>
            <a href="#waitlist" className="text-blue-600 hover:text-blue-700 font-bold text-sm flex items-center space-x-1.5 uppercase tracking-wide">
              <span>REGISTER AS CANDIDATE</span>
              <span>→</span>
            </a>
          </div>

          {/* For Recruiters */}
          <div className="bg-white p-10 rounded-2xl border border-slate-200 shadow-sm flex flex-col justify-between hover:border-slate-300 transition-colors">
            <div>
              <span className="text-indigo-600 font-mono text-xs font-bold tracking-widest uppercase mb-3 block">FOR RECRUITERS</span>
              <h3 className="text-2xl sm:text-3xl font-extrabold text-slate-900 mb-4">Connect directly with active builders.</h3>
              <p className="text-slate-600 text-sm leading-relaxed mb-6">
                Access direct engineering talent with granular precision. View their complete profiles, system experience, and match compatibility scores. Review verified resumes uploaded on storage and message candidates who are genuinely aligned with your technical index.
              </p>
              <ul className="space-y-3.5 mb-8">
                {["Post custom vacancies and salaries", "Direct high-percent Match Scoring", "Bypass spam cold-email filters", "Pre-qualified candidate leads"].map((benefit, i) => (
                  <li key={i} className="flex items-center space-x-3 text-xs text-slate-600">
                    <span className="text-indigo-600 font-bold">✔</span>
                    <span>{benefit}</span>
                  </li>
                ))}
              </ul>
            </div>
            <a href="#waitlist" className="text-indigo-600 hover:text-indigo-700 font-bold text-sm flex items-center space-x-1.5 uppercase tracking-wide">
              <span>REGISTER AS EMPLOYER</span>
              <span>→</span>
            </a>
          </div>
        </div>
      </section>

      {/* SECTION: DOWNLOAD APP / CALL TO ACTION */}
      <section id="download" className="py-24 bg-slate-50 border-y border-slate-100 text-center">
        <div className="max-w-4xl mx-auto px-6">
          <span className="text-blue-600 font-mono text-xs tracking-[0.2em] font-bold uppercase block mb-3">Install App</span>
          <h2 className="text-3xl sm:text-4xl font-extrabold text-slate-900 mb-4">
            Download the Align Android App
          </h2>
          <p className="text-slate-500 text-sm max-w-lg mx-auto mb-8">
            Install the production build directly on your Android device to experience symmetric swiping, chat mechanics, and real-time push events today.
          </p>
          
          <div className="inline-flex flex-col sm:flex-row items-center justify-center gap-4">
            <button 
              type="button"
              onClick={() => {
                alert("Align App APK compilation link is mounted live inside settings. You can generate a copy anytime from your AI Studio sidebar settings panel.");
              }}
              className="bg-blue-600 text-white hover:bg-blue-700 font-semibold px-8 py-3.5 rounded-xl text-sm transition-colors shadow-sm flex items-center justify-center space-x-2"
            >
              <span>Download Android APK Build</span>
              <span className="text-[10px] bg-white/20 px-1.5 py-0.5 rounded">1.0.0</span>
            </button>
            <span className="text-xs text-slate-400 font-medium sm:ml-2">iOS App Store coming soon (In Beta review)</span>
          </div>
        </div>
      </section>

      {/* SECTION: FAQ ACCORDION */}
      <section id="faq" className="py-28 bg-white">
        <div className="max-w-4xl mx-auto px-6">
          <div className="text-center mb-16">
            <span className="text-blue-600 font-mono text-xs tracking-[0.2em] font-bold uppercase">FAQS</span>
            <h2 className="text-3xl sm:text-4xl font-extrabold mt-3 text-slate-900">
              Frequently Asked Questions
            </h2>
          </div>

          <div className="space-y-4">
            {faqs.map((faq, index) => (
              <div key={index} className="bg-white border border-slate-200 rounded-xl overflow-hidden">
                <button
                  type="button"
                  onClick={() => toggleFaq(index)}
                  className="w-full px-6 py-5 text-left flex justify-between items-center bg-slate-50/50 hover:bg-slate-50 transition-colors"
                >
                  <span className="font-bold text-slate-900 text-sm sm:text-base">{faq.q}</span>
                  <span className="text-blue-600 font-bold text-lg select-none">
                    {activeFaq === index ? "−" : "+"}
                  </span>
                </button>
                {activeFaq === index && (
                  <div className="px-6 pb-5 text-xs sm:text-sm text-slate-600 leading-relaxed border-t border-slate-100 pt-5 bg-white">
                    {faq.a}
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* SECTION: WAITLIST FORM */}
      <section id="waitlist" className="py-28 max-w-4xl mx-auto px-6 text-center">
        <span className="text-blue-600 font-mono text-xs tracking-[0.2em] font-bold uppercase">Join the Movement</span>
        <h2 className="text-3xl sm:text-5xl font-extrabold mt-3 mb-4 text-slate-900">
          Get Early Access to Align.
        </h2>
        <p className="text-slate-500 text-sm max-w-xl mx-auto mb-12">
          Reserve your username and secure premium beta slots. We limit professional onboarding tiers to ensure balanced, high-conviction matches.
        </p>

        {isSubmitted ? (
          <div className="bg-slate-50 border border-slate-200 p-8 rounded-2xl max-w-md mx-auto text-center transform scale-100 transition-all">
            <div className="w-12 h-12 bg-blue-50 rounded-full flex items-center justify-center text-blue-600 mx-auto mb-4 text-xl">
              ✔
            </div>
            <h3 className="text-xl font-bold text-slate-900 mb-2">Welcome to the Waitlist!</h3>
            <p className="text-slate-600 text-xs leading-relaxed mb-6">
              We received your application for priority entry as a <span className="text-blue-600 font-bold">{role}</span>. Verification lines will expand shortly!
            </p>
            <button 
              type="button" 
              onClick={() => setIsSubmitted(false)}
              className="text-blue-600 hover:underline font-semibold font-mono text-xs uppercase"
            >
              Submit Another Email
            </button>
          </div>
        ) : (
          <form onSubmit={handleSubmitWaitlist} className="bg-white border border-slate-200 p-6 sm:p-10 rounded-2xl max-w-lg mx-auto text-left shadow-md">
            <div className="mb-6">
              <label className="block text-xs font-mono uppercase tracking-widest text-slate-500 mb-3 font-bold">
                I am registering as:
              </label>
              <div className="grid grid-cols-2 gap-4">
                <button
                  type="button"
                  onClick={() => setRole('Professional')}
                  className={`py-3.5 rounded-xl border text-xs sm:text-sm font-bold uppercase tracking-wider transition-all ${
                    role === 'Professional'
                      ? 'bg-blue-600 text-white border-blue-600 shadow-sm'
                      : 'bg-white text-slate-600 border-slate-200 hover:text-slate-900 hover:border-slate-300'
                  }`}
                >
                  💻 Developer
                </button>
                <button
                  type="button"
                  onClick={() => setRole('Recruiter')}
                  className={`py-3.5 rounded-xl border text-xs sm:text-sm font-bold uppercase tracking-wider transition-all ${
                    role === 'Recruiter'
                      ? 'bg-blue-600 text-white border-blue-600 shadow-sm'
                      : 'bg-white text-slate-600 border-slate-200 hover:text-slate-900 hover:border-slate-300'
                  }`}
                >
                  🤝 Recruiters
                </button>
              </div>
            </div>

            <div className="mb-6">
              <label className="block text-xs font-mono uppercase tracking-widest text-slate-500 mb-2 font-bold">
                Email Address
              </label>
              <input
                type="email"
                required
                placeholder="you@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="w-full bg-white border border-slate-200 focus:border-blue-500 focus:ring-2 focus:ring-blue-100 px-4 py-3.5 rounded-xl font-mono text-xs sm:text-sm text-slate-900 outline-none transition-all"
              />
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="w-full bg-blue-600 text-white hover:bg-blue-700 font-bold py-4 rounded-xl text-xs sm:text-sm uppercase tracking-widest transition-colors flex items-center justify-center space-x-2"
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
      <footer className="mt-auto border-t border-slate-100 bg-slate-50 py-12 px-6">
        <div className="max-w-7xl mx-auto flex flex-col md:flex-row items-center justify-between gap-6">
          <div className="text-center md:text-left">
            <span className="text-xl font-bold tracking-tight text-slate-900 block mb-1">
              ALIGN <span className="text-blue-600">•</span>
            </span>
            <p className="text-slate-500 text-[11px] font-mono">Precision Professional Concurrence Engine.</p>
          </div>
          <div className="flex space-x-6 text-xs text-slate-500">
            <span className="hover:text-blue-600 cursor-pointer transition-colors">Privacy Policy</span>
            <span>•</span>
            <span className="hover:text-blue-600 cursor-pointer transition-colors">Terms of Service</span>
            <span>•</span>
            <span className="hover:text-blue-600 cursor-pointer transition-colors">Contact Support</span>
          </div>
          <p className="text-[10px] text-slate-400 font-mono">&copy; 2026 Align. Careers Built on Mutual Context.</p>
        </div>
      </footer>
    </div>
  );
}
