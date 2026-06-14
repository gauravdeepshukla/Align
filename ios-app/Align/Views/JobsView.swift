//
//  JobsView.swift
//  Align
//

import SwiftUI

struct JobsView: View {
    @ObservedObject var jobViewModel: JobViewModel
    
    let backgroundDark = Color(red: 10/255, green: 10/255, blue: 11/255)
    let surfaceDark = Color(red: 18/255, green: 18/255, blue: 20/255)
    let primaryNeon = Color(red: 195/255, green: 255/255, blue: 46/255)
    let textPrimary = Color(red: 244/255, green: 244/255, blue: 246/255)
    let textSecondary = Color(red: 160/255, green: 165/255, blue: 181/255)
    let accentEmerald = Color(red: 16/255, green: 185/255, blue: 129/255)
    
    var body: some View {
        ZStack {
            backgroundDark.edgesIgnoringSafeArea(.all)
            
            VStack(alignment: .leading, spacing: 16) {
                // Header Panel Title
                VStack(alignment: .leading, spacing: 2) {
                    Text("VACANCIES")
                        .font(.system(size: 14, weight: .black, design: .monospaced))
                        .foregroundColor(primaryNeon)
                    Text("HIGH MATCH COMPATIBILITY CAREER PATHS")
                        .font(.system(size: 8, weight: .bold))
                        .foregroundColor(textSecondary)
                }
                .padding(.horizontal, 24)
                .padding(.top, 16)
                
                if jobViewModel.isLoading {
                    ProgressView()
                        .progressViewStyle(CircularProgressViewStyle(tint: primaryNeon))
                        .frame(maxWidth: .infinity, alignment: .center)
                        .padding(.top, 50)
                }
                
                ScrollView {
                    VStack(spacing: 16) {
                        ForEach(jobViewModel.jobs) { job in
                            VStack(alignment: .leading, spacing: 12) {
                                // Title & Match Compatibility Score badge
                                HStack(alignment: .top) {
                                    VStack(alignment: .leading, spacing: 4) {
                                        Text(job.title)
                                            .font(.system(size: 16, weight: .black))
                                            .foregroundColor(textPrimary)
                                        
                                        Text("\(job.company) • \(job.location)")
                                            .font(.system(size: 11, weight: .bold, design: .monospaced))
                                            .foregroundColor(primaryNeon)
                                    }
                                    Spacer()
                                    
                                    Text("\(job.matchScore)% MATCH")
                                        .font(.system(size: 10, weight: .bold, design: .monospaced))
                                        .foregroundColor(accentEmerald)
                                        .padding(.horizontal, 10)
                                        .padding(.vertical, 5)
                                        .background(accentEmerald.opacity(0.1))
                                        .cornerRadius(6)
                                }
                                
                                Text(job.description)
                                    .font(.system(size: 13))
                                    .foregroundColor(textSecondary)
                                    .lineLimit(4)
                                    .padding(.top, 4)
                                
                                // Skills Badge indicator
                                VStack(alignment: .leading, spacing: 6) {
                                    Text("SKILLS REQUIRED:")
                                        .font(.system(size: 9, weight: .bold, design: .monospaced))
                                        .foregroundColor(textSecondary)
                                    
                                    Text(job.skillsRequired)
                                        .font(.system(size: 11, weight: .semibold, design: .monospaced))
                                        .foregroundColor(textPrimary)
                                }
                                .padding(.top, 4)
                                
                                Spacer().frame(height: 4)
                                
                                HStack {
                                    Text(job.salary)
                                        .font(.system(size: 13, weight: .bold, design: .monospaced))
                                        .foregroundColor(textPrimary)
                                    
                                    Spacer()
                                    
                                    Button(action: {
                                        jobViewModel.applyToJob(jobId: job.id)
                                    }) {
                                        Text(job.isApplied ? "APPLIED SUCCESSFULLY ✔" : "APPLY DIRECT OPPORTUNITY")
                                            .font(.system(size: 10, weight: .bold, design: .monospaced))
                                            .foregroundColor(job.isApplied ? .white : backgroundDark)
                                            .padding(.horizontal, 14)
                                            .padding(.vertical, 10)
                                            .background(job.isApplied ? accentEmerald : primaryNeon)
                                            .cornerRadius(8)
                                    }
                                    .disabled(job.isApplied)
                                }
                            }
                            .padding()
                            .background(surfaceDark)
                            .cornerRadius(16)
                            .overlay(RoundedRectangle(cornerRadius: 16).stroke(Color.white.opacity(0.04), lineWidth: 1))
                        }
                    }
                    .padding(.horizontal, 24)
                }
            }
        }
    }
}
