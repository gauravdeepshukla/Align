//
//  SwipeView.swift
//  Align
//

import SwiftUI

struct SwipeView: View {
    @ObservedObject var networkingViewModel: NetworkingViewModel
    
    let backgroundDark = Color(red: 10/255, green: 10/255, blue: 11/255)
    let surfaceDark = Color(red: 18/255, green: 18/255, blue: 20/255)
    let primaryNeon = Color(red: 195/255, green: 255/255, blue: 46/255)
    let textPrimary = Color(red: 244/255, green: 244/255, blue: 246/255)
    let textSecondary = Color(red: 160/255, green: 165/255, blue: 181/255)
    
    @State private var offset: CGSize = .zero
    
    var body: some View {
        ZStack {
            backgroundDark.edgesIgnoringSafeArea(.all)
            
            VStack {
                // Discover Top Header
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("ALIGN DIRECT")
                            .font(.system(size: 14, weight: .black, design: .monospaced))
                            .foregroundColor(primaryNeon)
                        Text("REDUCING BROWSE FATIGUE")
                            .font(.system(size: 9, weight: .bold))
                            .foregroundColor(textSecondary)
                    }
                    Spacer()
                    
                    Text("\(networkingViewModel.candidates.count) LEFT")
                        .font(.system(size: 11, weight: .bold, design: .monospaced))
                        .foregroundColor(textPrimary)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 6)
                        .background(surfaceDark)
                        .cornerRadius(8)
                }
                .padding(.horizontal, 24)
                .padding(.top, 16)
                
                Spacer()
                
                if networkingViewModel.isLoading {
                    ProgressView()
                        .progressViewStyle(CircularProgressViewStyle(tint: primaryNeon))
                } else if networkingViewModel.candidates.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "hand.raised.fill")
                            .font(.system(size: 40))
                            .foregroundColor(textSecondary)
                        Text("Deck Exhausted for Today")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(textPrimary)
                        Text("You have fully reviewed today's targeted selection. New alignments load in dynamically soon!")
                            .font(.system(size: 12))
                            .foregroundColor(textSecondary)
                            .multilineTextAlignment(.center)
                            .padding(.horizontal, 40)
                        
                        Button(action: { networkingViewModel.fetchCandidates() }) {
                            Text("RE-POOL CANDIDATES")
                                .font(.system(size: 11, weight: .bold, design: .monospaced))
                                .foregroundColor(backgroundDark)
                                .padding(.horizontal, 16)
                                .padding(.vertical, 10)
                                .background(primaryNeon)
                                .cornerRadius(8)
                        }
                        .padding(.top, 8)
                    }
                } else {
                    // Render Top Candidate Swipe Card
                    let candidate = networkingViewModel.candidates.last!
                    
                    VStack(alignment: .leading, spacing: 0) {
                        // Image / Avatar Container
                        ZStack(alignment: .bottomLeading) {
                            if let photoUrl = candidate.profilePhotoUrl, let url = URL(string: photoUrl) {
                                AsyncImage(url: url) { image in
                                    image.resizable()
                                        .aspectRatio(contentMode: .fill)
                                } placeholder: {
                                    Color.surfaceDarkMock
                                }
                                .frame(height: 320)
                                .clipped()
                            } else {
                                Color.surfaceDarkMock
                                    .frame(height: 320)
                            }
                            
                            // Visual overlay gradient
                            LinearGradient(gradient: Gradient(colors: [.clear, backgroundDark.opacity(0.85)]), startPoint: .top, endPoint: .bottom)
                            
                            VStack(alignment: .leading, spacing: 4) {
                                HStack {
                                    Text(candidate.name)
                                        .font(.system(size: 24, weight: .bold))
                                        .foregroundColor(textPrimary)
                                    
                                    Spacer()
                                    
                                    Text("94% COMPATIBILITY")
                                        .font(.system(size: 10, weight: .bold, design: .monospaced))
                                        .foregroundColor(primaryNeon)
                                        .padding(.horizontal, 10)
                                        .padding(.vertical, 5)
                                        .background(backgroundDark.opacity(0.8))
                                        .cornerRadius(8)
                                        .overlay(RoundedRectangle(cornerRadius: 8).stroke(primaryNeon.opacity(0.25), lineWidth: 1))
                                }
                                
                                Text(candidate.headline)
                                    .font(.system(size: 14, weight: .semibold, design: .monospaced))
                                    .foregroundColor(primaryNeon)
                            }
                            .padding(20)
                        }
                        
                        // Bio Detail Box
                        VStack(alignment: .leading, spacing: 14) {
                            Text(candidate.bio)
                                .font(.system(size: 14, weight: .medium))
                                .foregroundColor(textPrimary)
                                .lineLimit(3)
                            
                            // Skills
                            HStack(spacing: 8) {
                                ForEach(candidate.skills.prefix(3), id: \.self) { skill in
                                    Text(skill)
                                        .font(.system(size: 11, weight: .semibold))
                                        .foregroundColor(textPrimary)
                                        .padding(.horizontal, 10)
                                        .padding(.vertical, 5)
                                        .background(Color.white.opacity(0.06))
                                        .cornerRadius(6)
                                }
                            }
                        }
                        .padding(20)
                    }
                    .background(surfaceDark)
                    .cornerRadius(20)
                    .padding(.horizontal, 20)
                    .overlay(RoundedRectangle(cornerRadius: 20).stroke(primaryNeon.opacity(0.15), lineWidth: 1).padding(.horizontal, 20))
                    .offset(offset)
                    .rotationEffect(.degrees(Double(offset.width / 15)))
                    .gesture(
                        DragGesture()
                            .onChanged { gesture in
                                self.offset = gesture.translation
                            }
                            .onEnded { gesture in
                                if gesture.translation.width > 120 {
                                    // Swipe Right
                                    networkingViewModel.swipeRight(candidate: candidate)
                                    self.offset = .zero
                                } else if gesture.translation.width < -120 {
                                    // Swipe Left
                                    networkingViewModel.swipeLeft(candidate: candidate)
                                    self.offset = .zero
                                } else {
                                    self.offset = .zero
                                }
                            }
                    )
                }
                
                Spacer()
                
                // Action Buttons Row
                if !networkingViewModel.candidates.isEmpty {
                    HStack(spacing: 40) {
                        Button(action: {
                            if let candidate = networkingViewModel.candidates.last {
                                withAnimation {
                                    networkingViewModel.swipeLeft(candidate: candidate)
                                }
                            }
                        }) {
                            Image(systemName: "xmark")
                                .font(.title2)
                                .foregroundColor(.red)
                                .frame(width: 60, height: 60)
                                .background(surfaceDark)
                                .clipShape(Circle())
                                .overlay(Circle().stroke(Color.red.opacity(0.2), lineWidth: 1))
                        }
                        
                        Button(action: {
                            if let candidate = networkingViewModel.candidates.last {
                                withAnimation {
                                    networkingViewModel.swipeRight(candidate: candidate)
                                }
                            }
                        }) {
                            Image(systemName: "checkmark")
                                .font(.title2)
                                .foregroundColor(primaryNeon)
                                .frame(width: 60, height: 60)
                                .background(surfaceDark)
                                .clipShape(Circle())
                                .overlay(Circle().stroke(primaryNeon.opacity(0.3), lineWidth: 1))
                        }
                    }
                    .padding(.bottom, 24)
                }
            }
        }
        .sheet(isPresented: $networkingViewModel.showMatchCelebration) {
            if let matchedUser = networkingViewModel.latestMatchedPartner {
                MatchSuccessView(partnerName: matchedUser.name, dismiss: {
                    networkingViewModel.showMatchCelebration = false
                })
            }
        }
    }
}

struct MatchSuccessView: View {
    var partnerName: String
    var dismiss: () -> Void
    
    let backgroundDark = Color(red: 10/255, green: 10/255, blue: 11/255)
    let primaryNeon = Color(red: 195/255, green: 255/255, blue: 46/255)
    
    var body: some View {
        ZStack {
            backgroundDark.edgesIgnoringSafeArea(.all)
            
            VStack(spacing: 30) {
                Spacer()
                
                Text("MUTUAL ALIGNMENT DECLARED!")
                    .font(.system(size: 12, weight: .bold, design: .monospaced))
                    .foregroundColor(primaryNeon)
                    .tracking(2)
                
                Text("IT'S A MATCH! 🚀")
                    .font(.system(size: 32, weight: .black))
                    .foregroundColor(.white)
                
                Text("You and \(partnerName) have expressed symmetric professional support. AI is indexing a custom icebreaker card now.")
                    .font(.system(size: 14))
                    .foregroundColor(.gray)
                    .multilineTextAlignment(.center)
                    .padding(.horizontal, 40)
                
                Spacer()
                
                Button(action: dismiss) {
                    Text("OPEN COMMUNICATIONS")
                        .font(.system(size: 14, weight: .bold, design: .monospaced))
                        .foregroundColor(backgroundDark)
                        .frame(maxWidth: .infinity)
                        .frame(height: 50)
                        .background(primaryNeon)
                        .cornerRadius(12)
                }
                .padding(.horizontal, 24)
                .padding(.bottom, 30)
            }
        }
    }
}

extension Color {
    static var surfaceDarkMock: Color {
        Color(red: 30/255, green: 30/255, blue: 35/255)
    }
}
