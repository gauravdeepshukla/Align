import type { Metadata } from 'next'
import './globals.css'

export const metadata: Metadata = {
  title: 'Align — High-Conviction Professional Matching',
  description: 'Align is an ultra-premium professional networking and mentorship platform that connects matchable experts, talent, and recruiters through swipe mechanics and AI-guided icebreakers.',
}

export default function RootLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return (
    <html lang="en" className="scroll-smooth">
      <head>
        <link rel="icon" href="/favicon.ico" sizes="any" />
        <link rel="preconnect" href="https://fonts.googleapis.com" />
        <link rel="preconnect" href="https://fonts.gstatic.com" crossOrigin="anonymous" />
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;850;900&display=swap" rel="stylesheet" />
      </head>
      <body className="bg-white text-slate-900 overflow-x-hidden font-sans antialiased selection:bg-blue-600/10 selection:text-blue-700" style={{ fontFamily: '"Inter", sans-serif' }}>
        {children}
      </body>
    </html>
  )
}
