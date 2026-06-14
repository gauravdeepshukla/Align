//
//  LoginView.swift
//  Align
//

import SwiftUI

struct LoginView: View {
    @EnvironmentObject var authViewModel: AuthViewModel
    @State private var showForgotPassword = false
    @State private var isNavigatingToRegister = false
    
    // Core custom colors matching the web + android CRED-like theme
    let backgroundDark = Color(red: 10/255, green: 10/255, blue: 11/255)
    let surfaceDark = Color(red: 18/255, green: 18/255, blue: 20/255)
    let primaryNeon = Color(red: 195/255, green: 255/255, blue: 46/255)
    let textPrimary = Color(red: 244/255, green: 244/255, blue: 246/255)
    let textSecondary = Color(red: 160/255, green: 165/255, blue: 181/255)
    
    var body: some View {
        NavigationView {
            ZStack {
                backgroundDark.edgesIgnoringSafeArea(.all)
                
                VStack(spacing: 24) {
                    Spacer()
                    
                    // Logo Banner
                    VStack(spacing: 8) {
                        Text("ALIGN")
                            .font(.system(size: 40, weight: .black, design: .monospaced))
                            .tracking(8)
                            .foregroundColor(primaryNeon)
                        
                        Text("HIGH CONVICTION PROFESSIONAL MATCHING")
                            .font(.system(size: 9, weight: .bold))
                            .tracking(1)
                            .foregroundColor(textSecondary)
                    }
                    .padding(.bottom, 30)
                    
                    // Form Area
                    VStack(alignment: .leading, spacing: 18) {
                        Text("EMAIL ADDRESS")
                            .font(.system(size: 11, weight: .bold, design: .monospaced))
                            .foregroundColor(primaryNeon)
                        
                        TextField("you@example.com", text: $authViewModel.email)
                            .keyboardType(.emailAddress)
                            .autocapitalization(.none)
                            .padding()
                            .background(surfaceDark)
                            .cornerRadius(10)
                            .foregroundColor(textPrimary)
                            .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.white.opacity(0.1), lineWidth: 1))
                        
                        Text("PASSWORD")
                            .font(.system(size: 11, weight: .bold, design: .monospaced))
                            .foregroundColor(primaryNeon)
                        
                        SecureField("••••••", text: $authViewModel.password)
                            .padding()
                            .background(surfaceDark)
                            .cornerRadius(10)
                            .foregroundColor(textPrimary)
                            .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.white.opacity(0.1), lineWidth: 1))
                        
                        // Forgot Password Link
                        Button(action: { showForgotPassword = true }) {
                            Text("Forgot password?")
                                .font(.system(size: 13, weight: .medium))
                                .foregroundColor(primaryNeon)
                        }
                        .frame(maxWidth: .infinity, alignment: .trailing)
                    }
                    .padding(.horizontal, 24)
                    
                    if let errorMessage = authViewModel.errorMessage {
                        Text(errorMessage)
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundColor(.red)
                            .padding(.horizontal, 24)
                            .multilineTextAlignment(.center)
                    }
                    
                    // Buttons Action Row
                    VStack(spacing: 12) {
                        Button(action: {
                            authViewModel.login()
                        }) {
                            HStack {
                                if authViewModel.isLoading {
                                    ProgressView()
                                        .progressViewStyle(CircularProgressViewStyle(tint: backgroundDark))
                                } else {
                                    Text("AUTHENTICATE")
                                        .font(.system(size: 14, weight: .bold, design: .monospaced))
                                        .foregroundColor(backgroundDark)
                                }
                            }
                            .frame(maxWidth: .infinity)
                            .frame(height: 50)
                            .background(primaryNeon)
                            .cornerRadius(12)
                            .shadow(color: primaryNeon.opacity(0.3), radius: 10, x: 0, y: 5)
                        }
                        .disabled(authViewModel.isLoading)
                        
                        // Google Authentication Button
                        Button(action: {
                            authViewModel.googleSignIn()
                        }) {
                            HStack(spacing: 10) {
                                Image(systemName: "g.circle")
                                    .font(.title3)
                                Text("CONTINUE WITH GOOGLE")
                                    .font(.system(size: 12, weight: .bold, design: .monospaced))
                            }
                            .foregroundColor(textPrimary)
                            .frame(maxWidth: .infinity)
                            .frame(height: 50)
                            .background(surfaceDark)
                            .cornerRadius(12)
                            .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.white.opacity(0.15), lineWidth: 1))
                        }
                        .disabled(authViewModel.isLoading)
                    }
                    .padding(.horizontal, 24)
                    
                    Spacer()
                    
                    // Navigation row to Signup View
                    NavigationLink(destination: RegisterView().environmentObject(authViewModel), isActive: $isNavigatingToRegister) {
                        Button(action: { isNavigatingToRegister = true }) {
                            HStack {
                                Text("New to Align?")
                                    .foregroundColor(textSecondary)
                                Text("Create account")
                                    .fontWeight(.bold)
                                    .foregroundColor(primaryNeon)
                            }
                            .font(.system(size: 14))
                        }
                    }
                    .padding(.bottom, 24)
                }
            }
            .navigationBarHidden(true)
            .sheet(isPresented: $showForgotPassword) {
                ForgotPasswordView().environmentObject(authViewModel)
            }
        }
    }
}
