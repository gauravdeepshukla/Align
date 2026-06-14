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
    <html lang="en" className="dark scroll-smooth">
      <head>
        <link rel="icon" href="/favicon.ico" sizes="any" />
      </head>
      <body className="bg-background text-textPrimary select-none overflow-x-hidden">
        {children}
      </body>
    </html>
  )
}
