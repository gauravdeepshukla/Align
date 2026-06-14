"use client";

import React, { useState } from 'react';

export default function Home() {
  const [email, setEmail] = useState('');
  const [role, setRole] = useState('Professional');
  const [isSubmitted, setIsSubmitted] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  
  // FAQs State
  const [activeFaq, setActiveFaq] = useState<number | null>(null);

  // Active iPhone visual mockup tabs to showcase screens live on the website
  const [mockupScreen, setMockupScreen] = useState('swipe'); // swipe, match, chat, jobs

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
      a: "Align is built on focus and high-conviction intent. We completely replaced the infinite news feed, self-promoting essays, and automated cold-recruiting with symmetric Swipe matching. You only interact with high-quality professionals where mutual professional respect has been established."
    },
    {
      q: "How does the matching compatibility index run on iOS and Android?",
      a: "Our system calculates an instant Compatibility Score between developers, product experts, founders, and active roles. This evaluates real technical skill sets, previous milestones, engineering constraints, and target compensation ranges."
    },
    {
      q: "Is Align free for candidates?",
      a: "Completely. Professionals can build digital portfolios, swipe candidates or jobs, utilize companion AI topics, and upload resume indices free of charge. Align Pro is available optional for extended capabilities."
    },
    {
      q: "How secure is my portfolio and resume data?",
      a: "All portfolios, resume files, and message records are encrypted and stored inside industry-certified Firebase Cloud Storage and Firestore buckets with absolute privacy standards. No unauthorized crawler can index your data."
    }
  ];

  const walkthroughSteps = [
    {
      id: "profile",
      stepNum: "01",
      title: "Create Profile",
      description: "Build an elegant, clutter-free professional card showcasing your real milestones, stack focus, and verified resume index.",
      icon: (
        <svg className="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
        </svg>
      )
    },
    {
      id: "swipe",
      stepNum: "02",
      title: "Swipe Selectively",
      description: "Browse curated, high-relevance professional cards. Simple swipe right to express interest, or swipe left to pass.",
      icon: (
        <svg className="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
        </svg>
      )
    },
    {
      id: "match",
      stepNum: "03",
      title: "Mutual Match",
      description: "When interest is symmetric, an instant mutual match triggers. No unsolicited spam, just confirmed resonance.",
      icon: (
        <svg className="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9 12l2 2 4-4m5h2a2 2 0 002-2V7a2 2 0 00-2-2H2a2 2 0 00-2 2v10a2 2 0 002 2h2a2 2 0 002-2V7" />
        </svg>
      )
    },
    {
      id: "chat",
      stepNum: "04",
      title: "Smart Chat",
      description: "Unlock immediate real-time chat. Align provides context-aware AI icebreakers to transition the conversation smoothly.",
      icon: (
        <svg className="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
        </svg>
      )
    },
    {
      id: "grow",
      stepNum: "05",
      title: "Grow Career",
      description: "Apply with single-tap credentials directly to vetted roles featuring transparent salaries and direct backend routing.",
      icon: (
        <svg className="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M13 7h8m0 0v8m0-8l-8 8-4-4-6 6" />
        </svg>
      )
    }
  ];

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 flex flex-col font-sans">
      
      {/* HEADER / NAVIGATION */}
      <header className="sticky top-0 bg-white/80 backdrop-blur-md border-b border-slate-200/60 z-50">
        <div className="max-w-6xl mx-auto px-6 py-4 flex items-center justify-between">
          <div className="flex items-center space-x-3">
            <span className="text-lg font-bold tracking-tight text-slate-900 flex items-center">
              <span>Align</span>
              <span className="ml-[3px] text-blue-600 font-extrabold text-lg">•</span>
            </span>
            <span className="text-[10px] bg-slate-100 border border-slate-200 text-slate-600 font-semibold px-2 py-0.5 rounded-full">iOS & Android Beta</span>
          </div>
          
          <nav className="hidden md:flex space-x-8 text-sm font-medium text-slate-600">
            <a href="#walkthrough" className="hover:text-slate-900 transition-colors">How it works</a>
            <a href="#comparison" className="hover:text-slate-900 transition-colors">LinkedIn vs Align</a>
            <a href="#audience" className="hover:text-slate-900 transition-colors">Our Audience</a>
            <a href="#faq" className="hover:text-slate-900 transition-colors">FAQ</a>
          </nav>
          
          <div className="flex items-center space-x-3">
            <a href="#waitlist" className="bg-slate-950 text-white hover:bg-slate-800 text-xs font-semibold px-4 py-2.5 rounded-lg transition-all tracking-wide">
              Join Early Access
            </a>
          </div>
        </div>
      </header>

      {/* HERO SECTION */}
      <section className="relative pt-20 pb-24 md:pt-28 md:pb-36 px-6 overflow-hidden bg-white border-b border-slate-200/50">
        {/* Subtle decorative grid overlay to give Linear/Apple modern design */}
        <div className="absolute inset-0 bg-[linear-gradient(to_right,#f1f5f9_1px,transparent_1px),linear-gradient(to_bottom,#f1f5f9_1px,transparent_1px)] bg-[size:4rem_4rem] [mask-image:radial-gradient(ellipse_60%_50%_at_50%_0%,#000_70%,transparent_100%)] opacity-60"></div>
        
        <div className="relative max-w-6xl mx-auto grid grid-cols-1 lg:grid-cols-12 gap-16 items-center">
          
          {/* Hero Left Content Column */}
          <div className="lg:col-span-7 flex flex-col items-start text-left">
            <div className="inline-flex items-center space-x-2 bg-blue-50/70 border border-blue-100/60 px-3.5 py-1.5 rounded-full mb-6">
              <span className="w-1.5 h-1.5 rounded-full bg-blue-600 animate-pulse"></span>
              <span className="text-blue-700 font-mono text-[10px] font-bold tracking-wider uppercase">Venture Backed Professional Match Platform</span>
            </div>
            
            <h1 className="text-4xl sm:text-5xl md:text-6xl font-black tracking-tight text-slate-900 leading-[1.08] mb-6">
              Meet the right professionals faster.
            </h1>
            
            <p className="text-slate-600 text-base sm:text-lg md:text-xl font-normal leading-relaxed mb-10 max-w-xl">
              Align merges the direct feedback loop of swipe matchmaking with high-conviction careers. Built specifically for modern developers, founders, and recruiters.
            </p>

            {/* Premium CTA Buttons */}
            <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-4 w-full sm:w-auto">
              <a 
                href="#waitlist"
                className="bg-blue-600 text-white hover:bg-blue-700 text-sm font-semibold px-7 py-3.5 rounded-xl shadow-md shadow-blue-600/10 transition-all flex items-center justify-center space-x-2 tracking-wide"
              >
                <span>Join Early Access</span>
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M14 5l7 7m0 0l-7 7m7-7H3" />
                </svg>
              </a>
              
              <a 
                href="#download"
                className="bg-slate-900 text-white hover:bg-slate-800 text-sm font-semibold px-7 py-3.5 rounded-xl transition-all flex items-center justify-center space-x-2 border border-slate-800"
              >
                <span>Download Android Beta</span>
                <span className="text-[10px] bg-slate-800 text-slate-300 font-mono px-1.5 py-0.5 rounded font-bold">APK</span>
              </a>
            </div>

            {/* Micro Metadata specs feedback */}
            <div className="flex items-center space-x-6 mt-10 text-xs text-slate-400 font-mono">
              <div className="flex items-center space-x-1.5">
                <svg className="w-4 h-4 text-emerald-500" fill="currentColor" viewBox="0 0 20 20">
                  <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                </svg>
                <span>Active Firebase Auth & DB</span>
              </div>
              <div className="flex items-center space-x-1.5">
                <svg className="w-4 h-4 text-emerald-500" fill="currentColor" viewBox="0 0 20 20">
                  <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                </svg>
                <span>Secure PDF Uploads</span>
              </div>
            </div>
          </div>

          {/* Hero Right iPhone interactive mockup element */}
          <div className="lg:col-span-5 flex justify-center">
            <div className="relative w-full max-w-[320px] aspect-[9/18.5] bg-slate-950 rounded-[48px] p-3.5 shadow-2xl shadow-slate-950/20 ring-12 ring-slate-900 border border-slate-800/80">
              {/* iPhone Notch */}
              <div className="absolute top-0 left-1/2 transform -translate-x-1/2 h-5 w-32 bg-slate-950 rounded-b-2xl z-10 flex items-center justify-center">
                <span className="w-1.5 h-1.5 rounded-full bg-slate-900/80 inline-block mr-1"></span>
                <span className="w-10 h-0.5 bg-slate-900 rounded-full inline-block"></span>
              </div>

              {/* Mockup screen selector tabs inside iPhone */}
              <div className="absolute -left-12 top-20 flex flex-col space-y-2.5">
                {[
                  { id: 'swipe', label: 'Swipe', ic: '🎴' },
                  { id: 'match', label: 'Match', ic: '🔥' },
                  { id: 'chat', label: 'Chat', ic: '💬' },
                  { id: 'jobs', label: 'Jobs', ic: '💼' }
                ].map((tab) => (
                  <button
                    key={tab.id}
                    onClick={() => setMockupScreen(tab.id)}
                    className={`p-2.5 rounded-xl border text-xs font-bold shadow-sm transition-all flex items-center justify-center duration-200 ${
                      mockupScreen === tab.id
                        ? 'bg-blue-600 text-white border-blue-600 scale-105'
                        : 'bg-white text-slate-700 border-slate-200 hover:bg-slate-50'
                    }`}
                    title={tab.label}
                  >
                    <span>{tab.ic}</span>
                  </button>
                ))}
              </div>

              {/* iPhone Screen Container */}
              <div className="w-full h-full rounded-[38px] bg-slate-950 overflow-hidden relative border border-slate-900 text-white font-sans text-left flex flex-col">
                
                {/* Mockup Screen Header Status Bar */}
                <div className="h-8 pt-3 px-5 flex justify-between items-center text-[10px] font-bold text-slate-400">
                  <span>9:41</span>
                  <div className="flex space-x-1 items-center">
                    <span>5G</span>
                    <span className="w-3.5 h-2 border border-slate-400 rounded-sm inline-block"></span>
                  </div>
                </div>

                {/* Sub-Header app design */}
                <div className="px-4 py-2 border-b border-slate-900/50 flex justify-between items-center">
                  <div className="flex items-center space-x-1.5">
                    <span className="text-sm font-black tracking-widest text-blue-500">ALIGN</span>
                  </div>
                  <span className="text-[9px] bg-slate-900 border border-slate-800 text-slate-300 font-mono px-1.5 py-0.5 rounded">UTC ACTIVE</span>
                </div>

                {/* Dynamic Screen Content */}
                <div className="flex-1 p-4 flex flex-col justify-between overflow-y-auto">
                  
                  {mockupScreen === 'swipe' && (
                    <div className="flex-1 flex flex-col justify-between">
                      <div className="bg-slate-900/60 rounded-xl p-3 border border-slate-800">
                        <div className="flex justify-between items-start mb-2">
                          <span className="text-xs font-mono font-bold text-blue-400">Elena Rostova</span>
                          <span className="text-[9px] bg-blue-500/10 text-blue-400 px-1.5 py-0.5 rounded font-bold font-mono">92% MATCH</span>
                        </div>
                        <p className="text-[10px] text-slate-400 font-mono">Motion Designer • CRED</p>
                        <p className="text-[11px] text-slate-200 mt-2 leading-relaxed">
                          "Delivering high visual animations, luxury direct-to-consumer features, and design systems."
                        </p>
                      </div>
                      
                      <div className="space-y-2 mt-4">
                        <div className="flex space-x-1 text-[9px] text-slate-400">
                          <span className="bg-slate-900 px-2 py-0.5 rounded">SwiftUI</span>
                          <span className="bg-slate-900 px-2 py-0.5 rounded">Design Systems</span>
                          <span className="bg-slate-900 px-2 py-0.5 rounded">Figma</span>
                        </div>
                        <div className="flex justify-between gap-2.5 pt-2">
                          <div className="flex-1 bg-slate-900 hover:bg-slate-800 p-2.5 rounded-lg text-center text-xs text-red-500 font-bold border border-red-500/20 cursor-pointer transition-all">✕ Pass</div>
                          <div className="flex-1 bg-blue-600 hover:bg-blue-700 p-2.5 rounded-lg text-center text-xs text-white font-bold cursor-pointer transition-all">✔ Match</div>
                        </div>
                      </div>
                    </div>
                  )}

                  {mockupScreen === 'match' && (
                    <div className="flex-1 flex flex-col items-center justify-center text-center space-y-4 py-8">
                      <span className="text-[28px]">⚡</span>
                      <h4 className="text-xs font-mono font-bold tracking-widest text-emerald-400">Symmetric Connection!</h4>
                      <p className="text-sm font-bold text-white">Symmetric Alignment Discovered</p>
                      <p className="text-[10px] text-slate-400 px-2">
                        You and Elena Rostova have both matched. AI is ready to draft credentials.
                      </p>
                      <div className="bg-blue-600 font-bold text-[10px] tracking-wider uppercase px-4 py-2 rounded-full cursor-pointer mt-2 text-white">
                        Begin Chat
                      </div>
                    </div>
                  )}

                  {mockupScreen === 'chat' && (
                    <div className="flex-1 flex flex-col justify-between">
                      <div className="space-y-2.5">
                        <div className="flex justify-start">
                          <div className="bg-slate-900 p-2 rounded-lg max-w-[80%] text-[10.5px] leading-relaxed text-slate-300">
                            "Outstanding profile match. What mobile stack is Align running in your repository?"
                          </div>
                        </div>
                        <div className="flex justify-end">
                          <div className="bg-blue-600 p-2 rounded-lg max-w-[80%] text-[10.5px] leading-relaxed text-white">
                            "We compile with high-conviction SwiftUI and Kotlin Multiplatform."
                          </div>
                        </div>
                        <div className="flex justify-start">
                          <div className="bg-slate-900 p-2 rounded-lg max-w-[80%] text-[10.5px] leading-relaxed text-slate-300">
                            "Excellent. Clean focus."
                          </div>
                        </div>
                      </div>
                      <div className="mt-4 bg-slate-900 rounded-lg p-2 flex items-center border border-slate-800">
                        <span className="text-[10px] text-slate-500 flex-1">Write premium response...</span>
                        <span className="text-xs">✉</span>
                      </div>
                    </div>
                  )}

                  {mockupScreen === 'jobs' && (
                    <div className="flex-1 flex flex-col justify-between">
                      <div className="space-y-3">
                        <div className="bg-slate-900/80 rounded-xl p-3 border border-slate-800">
                          <h5 className="text-[11px] font-bold text-white">Interactive iOS Architect</h5>
                          <p className="text-[9px] text-blue-400 font-mono">CRED • Bangalore (Hybrid)</p>
                          <p className="text-[9.5px] text-slate-400 mt-1">Salary: $120k • 92% Match Score</p>
                        </div>
                        <div className="bg-slate-900/80 rounded-xl p-3 border border-slate-800">
                          <h5 className="text-[11px] font-bold text-white">Terminal SDK Dev Lead</h5>
                          <p className="text-[9px] text-blue-400 font-mono">Stripe • Remote</p>
                          <p className="text-[9.5px] text-slate-400 mt-1">Salary: $180k - $240k • 96% Match</p>
                        </div>
                      </div>
                      <div className="bg-blue-600 p-2.5 rounded-lg text-center text-xs font-bold text-white cursor-pointer transition-all">
                        Apply to Matches
                      </div>
                    </div>
                  )}

                </div>

                {/* iPhone Home indicator line bottom */}
                <div className="h-4 pb-2 flex justify-center items-center">
                  <span className="w-20 h-1 bg-slate-700 rounded-full inline-block"></span>
                </div>
              </div>
            </div>
          </div>
          
        </div>
      </section>

      {/* SOCIAL PROOF SECTION */}
      <section className="py-16 bg-white border-b border-slate-200/60 text-center">
        <div className="max-w-6xl mx-auto px-6">
          <p className="text-xs font-mono font-bold uppercase text-slate-400 tracking-widest mb-8">
            Designed for ambitious builders at world-class organizations
          </p>
          <div className="flex flex-wrap justify-center items-center gap-8 sm:gap-16 opacity-40 grayscale hover:opacity-60 transition-opacity duration-300">
            {/* Stripe */}
            <span className="text-slate-900 text-lg font-black tracking-tight font-mono">STRIPE</span>
            {/* Linear */}
            <span className="text-slate-900 text-lg font-bold tracking-tight">Linear</span>
            {/* Apple */}
            <span className="text-slate-900 text-lg font-semibold">Apple</span>
            {/* Notion */}
            <span className="text-slate-900 text-lg font-bold">Notion</span>
            {/* Vercel */}
            <span className="text-slate-900 text-lg font-black tracking-widest">▲ VERCEL</span>
            {/* CRED */}
            <span className="text-slate-900 text-lg font-bold tracking-widest font-mono">CRED</span>
          </div>
        </div>
      </section>

      {/* PRODUCT WALKTHROUGH SECTION */}
      <section id="walkthrough" className="py-24 bg-white">
        <div className="max-w-6xl mx-auto px-6">
          <div className="text-center max-w-2xl mx-auto mb-16">
            <span className="text-blue-600 font-mono text-xs font-bold tracking-wider uppercase">How Align Works</span>
            <h2 className="text-3xl sm:text-4xl font-extrabold text-slate-900 tracking-tight mt-3">
              The high-conviction product cycle.
            </h2>
            <p className="text-slate-500 text-sm sm:text-base mt-2">
              We engineered a direct sequence to eliminate outbound recruiting friction and swipe fatigue.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-5 gap-6 relative">
            {walkthroughSteps.map((step, index) => (
              <div 
                key={step.id}
                className="relative bg-slate-50 border border-slate-200/60 p-6 rounded-2xl flex flex-col justify-between transition-all duration-300 hover:border-slate-300 shadow-sm"
              >
                <div>
                  <div className="flex justify-between items-center mb-6">
                    <span className="text-xs font-mono font-bold text-slate-400 uppercase">Step {step.stepNum}</span>
                    <div className="w-8 h-8 rounded-lg bg-blue-50/60 flex items-center justify-center">
                      {step.icon}
                    </div>
                  </div>
                  <h3 className="text-base font-bold text-slate-900 mb-2">{step.title}</h3>
                  <p className="text-slate-600 text-xs leading-relaxed">{step.description}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* COMPARISON TABLE SECTION */}
      <section id="comparison" className="py-24 bg-slate-100/50 border-y border-slate-200/60">
        <div className="max-w-4xl mx-auto px-6">
          <div className="text-center max-w-2xl mx-auto mb-16">
            <span className="text-blue-600 font-mono text-xs font-bold tracking-wider uppercase">Vetted Distinctions</span>
            <h2 className="text-3xl sm:text-4xl font-extrabold text-slate-900 tracking-tight mt-3">
              LinkedIn vs Align
            </h2>
            <p className="text-slate-500 text-sm mt-2">
              How our focused interaction model compares directly with legacy professional directories.
            </p>
          </div>

          <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
            <div className="grid grid-cols-3 bg-slate-50 border-b border-slate-200 text-xs font-mono font-bold uppercase tracking-wider text-slate-600 px-6 py-4">
              <div>CRITERIA</div>
              <div>LINKEDIN</div>
              <div className="text-blue-600">ALIGN</div>
            </div>
            
            {[
              {
                criteria: "Your Feed",
                linkedin: "Infinite spam of self-congratulations, influencer essays, and automated noise.",
                align: "Zero social feeds. Built entirely as matching decks prioritized by clean technical compatibility."
              },
              {
                criteria: "Interaction Model",
                linkedin: "Cold outbound message spam and generic connection farming.",
                align: "Symmetric Match Consent. Only matched connections can initialize messaging keys."
              },
              {
                criteria: "Job Transparency",
                linkedin: "Confusing salary ranges, complex redirect processes, and ghosting.",
                align: "100% upfront baseline compensation declarations. Apply direct with 1-click verified resumes."
              },
              {
                criteria: "Recruiter Bouts",
                linkedin: "Excessive volume of unqualified robotic pitches from copy-paste templates.",
                align: "Highly selective Daily Deck limitations. Safeguards response quality and eliminates fatigue."
              }
            ].map((row, idx) => (
              <div 
                key={idx} 
                className="grid grid-cols-3 text-xs sm:text-sm border-b border-slate-100 last:border-none px-6 py-5 hover:bg-slate-50/50 transition-colors"
              >
                <div className="font-mono font-bold text-slate-800 text-[11px] uppercase tracking-wider">{row.criteria}</div>
                <div className="text-slate-500 pr-4 leading-relaxed text-xs">{row.linkedin}</div>
                <div className="text-slate-900 font-medium pl-3 border-l-2 border-blue-500/30 leading-relaxed text-xs">{row.align}</div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* SEPARATE AUDIENCE SECTIONS */}
      <section id="audience" className="py-24 bg-white">
        <div className="max-w-6xl mx-auto px-6">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-12">
            
            {/* For Professionals Container */}
            <div className="border border-slate-200 p-8 sm:p-10 rounded-3xl bg-slate-50/30 flex flex-col justify-between hover:border-slate-300 transition-colors shadow-sm">
              <div>
                <div className="inline-block bg-blue-50 text-blue-600 font-mono text-[10px] font-bold uppercase tracking-widest px-2.5 py-1 rounded mb-4">
                  For Professionals
                </div>
                <h3 className="text-2xl font-extrabold text-slate-950 mb-4">
                  Match with validated opportunities. Skip the spam cycles.
                </h3>
                <p className="text-slate-600 text-sm sm:text-base leading-relaxed mb-6">
                  Build your anonymous or public developer card, attach your credentials securely via Firebase, and let our proprietary matching scores showcase your background to builders.
                </p>
                <ul className="space-y-3 mb-8 text-xs text-slate-700">
                  <li className="flex items-center space-x-2.5">
                    <span className="text-blue-600">✔</span>
                    <span>Direct direct PDF uploads with custom Firestore indexing</span>
                  </li>
                  <li className="flex items-center space-x-2.5">
                    <span className="text-blue-600">✔</span>
                    <span>Secure chat locks to block unsolicited employer prompts</span>
                  </li>
                  <li className="flex items-center space-x-2.5">
                    <span className="text-blue-600">✔</span>
                    <span>Upfront compensation declarations and vetted specs</span>
                  </li>
                </ul>
              </div>
              <a href="#waitlist" className="bg-slate-900 text-white hover:bg-slate-800 font-semibold text-center text-xs px-5 py-3 rounded-xl transition-all">
                Submit Candidate Profile
              </a>
            </div>

            {/* For Recruiters Container */}
            <div className="border border-slate-200 p-8 sm:p-10 rounded-3xl bg-slate-50/30 flex flex-col justify-between hover:border-slate-300 transition-colors shadow-sm">
              <div>
                <div className="inline-block bg-purple-50 text-purple-600 font-mono text-[10px] font-bold uppercase tracking-widest px-2.5 py-1 rounded mb-4">
                  For Recruiters & Founders
                </div>
                <h3 className="text-2xl font-extrabold text-slate-950 mb-4">
                  Quality candidates with symmetric interest.
                </h3>
                <p className="text-slate-600 text-sm sm:text-base leading-relaxed mb-6">
                  Stop spending hours reviewing noisy spreadsheets or cold emailing unengaged talent. Spot vetted developers with verified portfolios who matched with you proactively.
                </p>
                <ul className="space-y-3 mb-8 text-xs text-slate-700">
                  <li className="flex items-center space-x-2.5">
                    <span className="text-purple-600">✔</span>
                    <span>Zero upfront retainer costs. Register and list vacancies for free</span>
                  </li>
                  <li className="flex items-center space-x-2.5">
                    <span className="text-purple-600">✔</span>
                    <span>High-relevance candidate profiles with verified resume stacks</span>
                  </li>
                  <li className="flex items-center space-x-2.5">
                    <span className="text-purple-600">✔</span>
                    <span>Unmatched response rates triggered by prior matchmaking approvals</span>
                  </li>
                </ul>
              </div>
              <a href="#waitlist" className="bg-slate-900 text-white hover:bg-slate-800 font-semibold text-center text-xs px-5 py-3 rounded-xl transition-all">
                Register Employer Dashboard
              </a>
            </div>

          </div>
        </div>
      </section>

      {/* DOWNLOAD SECTION */}
      <section id="download" className="py-20 bg-slate-900 text-white text-center relative overflow-hidden">
        {/* Subtle dark layout coordinates overlay */}
        <div className="absolute inset-0 bg-[radial-gradient(ellipse_50%_50%_at_50%_50%,#2563eb1a,transparent_100%)]"></div>
        <div className="relative max-w-4xl mx-auto px-6">
          <span className="text-blue-500 font-mono text-xs font-bold tracking-widest uppercase block mb-3">Instant Client Access</span>
          <h2 className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight mb-4">
            Download the Align Android Beta
          </h2>
          <p className="text-slate-400 text-sm max-w-md mx-auto mb-8">
            Install our compiled build directly on your favorite mobile terminal to evaluate actual messaging locks, custom portfolios, and swiping routines.
          </p>
          
          <div className="flex flex-col sm:flex-row items-center justify-center gap-4">
            <button 
              type="button"
              onClick={() => {
                alert("The compiled application APK can be generated instantly inside the sidebar workspace settings! Select settings, build and download to deploy straight onto your terminal.");
              }}
              className="w-full sm:w-auto bg-blue-600 hover:bg-blue-700 text-white font-bold px-8 py-3.5 rounded-xl text-sm transition-all"
            >
              <span>Download Android Client (APK)</span>
            </button>
            <span className="text-xs text-slate-400 font-mono">App Store Release Under Apple Beta Review</span>
          </div>
        </div>
      </section>

      {/* ACCORDION FAQ SECTION */}
      <section id="faq" className="py-24 bg-white">
        <div className="max-w-3xl mx-auto px-6">
          <div className="text-center max-w-md mx-auto mb-16">
            <span className="text-blue-600 font-mono text-xs font-bold tracking-wider uppercase">Frictionless Inquiries</span>
            <h2 className="text-3xl font-extrabold text-slate-900 tracking-tight mt-3">FAQ</h2>
          </div>

          <div className="space-y-4">
            {faqs.map((faq, index) => (
              <div 
                key={index} 
                className="bg-slate-50/50 border border-slate-200/60 rounded-2xl overflow-hidden transition-all duration-300"
              >
                <button
                  type="button"
                  onClick={() => toggleFaq(index)}
                  className="w-full px-6 py-5 text-left flex justify-between items-center hover:bg-slate-50 transition-colors"
                >
                  <span className="font-bold text-slate-900 text-xs sm:text-sm">{faq.q}</span>
                  <span className="text-blue-600 font-bold ml-4">
                    {activeFaq === index ? "−" : "+"}
                  </span>
                </button>
                {activeFaq === index && (
                  <div className="px-6 pb-5 text-xs sm:text-sm text-slate-600 leading-relaxed border-t border-slate-100/50 pt-4 bg-white">
                    {faq.a}
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* WAITLIST SECTION */}
      <section id="waitlist" className="py-24 bg-slate-50 border-t border-slate-200/50">
        <div className="max-w-xl mx-auto px-6 text-center">
          <span className="text-blue-600 font-mono text-xs font-bold tracking-widest uppercase block mb-3">Next cohort boarding now</span>
          <h2 className="text-3xl sm:text-4xl font-extrabold text-slate-900 tracking-tight mb-4">
            Join Early Access
          </h2>
          <p className="text-slate-500 text-xs sm:text-sm max-w-md mx-auto mb-10 leading-relaxed">
            Reserve your expert handle and lock-in premium matching advantages before matching limits freeze.
          </p>

          {isSubmitted ? (
            <div className="bg-white border border-slate-200/80 p-8 rounded-3xl shadow-sm text-center">
              <div className="w-12 h-12 bg-emerald-50 rounded-full flex items-center justify-center text-emerald-600 mx-auto mb-4 text-xl">
                ✔
              </div>
              <h3 className="text-lg font-bold text-slate-900 mb-1">Appointment Saved!</h3>
              <p className="text-slate-500 text-xs leading-relaxed mb-6">
                You are registered for waitlisting as a <span className="text-blue-600 font-bold">{role}</span>. Secure credential details will follow via email as slots become compatible.
              </p>
              <button 
                type="button" 
                onClick={() => setIsSubmitted(false)}
                className="text-xs text-blue-600 hover:underline font-mono uppercase font-bold"
              >
                Submit another email
              </button>
            </div>
          ) : (
            <form onSubmit={handleSubmitWaitlist} className="bg-white border border-slate-200 p-6 sm:p-8 rounded-3xl shadow-sm text-left">
              <div className="mb-6">
                <label className="block text-xs font-mono font-bold uppercase tracking-wider text-slate-400 mb-3">
                  I am a:
                </label>
                <div className="grid grid-cols-2 gap-3">
                  <button
                    type="button"
                    onClick={() => setRole('Professional')}
                    className={`py-3 rounded-xl border text-xs font-bold uppercase transition-all ${
                      role === 'Professional'
                        ? 'bg-slate-900 text-white border-slate-900'
                        : 'bg-white text-slate-600 border-slate-200 hover:bg-slate-50'
                    }`}
                  >
                    🚀 Professional
                  </button>
                  <button
                    type="button"
                    onClick={() => setRole('Recruiter')}
                    className={`py-3 rounded-xl border text-xs font-bold uppercase transition-all ${
                      role === 'Recruiter'
                        ? 'bg-slate-900 text-white border-slate-900'
                        : 'bg-white text-slate-600 border-slate-200 hover:bg-slate-50'
                    }`}
                  >
                    🤝 Recruiter
                  </button>
                </div>
              </div>

              <div className="mb-6">
                <label className="block text-xs font-mono font-bold uppercase tracking-wider text-slate-400 mb-2">
                  Email Address
                </label>
                <input
                  type="email"
                  required
                  placeholder="name@company.com"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="w-full bg-slate-50/50 border border-slate-200 focus:border-blue-500 px-4 py-3.5 rounded-xl font-mono text-xs sm:text-sm text-slate-900 outline-none transition-all"
                />
              </div>

              <button
                type="submit"
                disabled={submitting}
                className="w-full bg-blue-600 hover:bg-blue-700 text-white font-bold py-4 rounded-xl text-xs sm:text-sm uppercase tracking-wider transition-all"
              >
                {submitting ? 'Authenticating Access...' : 'Secure Early Access'}
              </button>
            </form>
          )}
        </div>
      </section>

      {/* FOOTER */}
      <footer className="mt-auto border-t border-slate-200 bg-white py-12 px-6">
        <div className="max-w-6xl mx-auto flex flex-col md:flex-row items-center justify-between gap-6">
          <div className="text-center md:text-left">
            <span className="text-base font-bold tracking-tight text-slate-900 block mb-1">
              Align<span className="text-blue-600">•</span>
            </span>
            <p className="text-slate-400 text-[10px] font-mono">Concurrence matching engine with consensus verification.</p>
          </div>
          <div className="flex space-x-6 text-xs text-slate-500">
            <span className="hover:text-slate-900 cursor-pointer transition-colors">Privacy Policy</span>
            <span>•</span>
            <span className="hover:text-slate-900 cursor-pointer transition-colors">Terms of Service</span>
            <span>•</span>
            <span className="hover:text-slate-900 cursor-pointer transition-colors">Contact Support</span>
          </div>
          <p className="text-[10px] text-slate-400 font-mono">&copy; 2026 Align. Vetted careers.</p>
        </div>
      </footer>
    </div>
  );
}
