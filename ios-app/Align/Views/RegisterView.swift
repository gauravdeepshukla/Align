//
//  RegisterView.swift
//  Align
//

import SwiftUI

struct RegisterView: View {
    @EnvironmentObject var authViewModel: AuthViewModel
    @Environment(\.presentationMode) var presentationMode
    
    let backgroundDark = Color(red: 10/255, green: 10/255, blue: 11/255)
    let surfaceDark = Color(red: 18/255, green: 18/255, blue: 20/255)
    let primaryNeon = Color(red: 195/255, green: 255/255, blue: 46/255)
    let textPrimary = Color(red: 244/255, green: 244/255, blue: 246/255)
    let textSecondary = Color(red: 160/255, green: 165/255, blue: 181/255)
    
    var body: some View {
        ZStack {
            backgroundDark.edgesIgnoringSafeArea(.all)
            
            VStack(spacing: 24) {
                // Header Bar
                HStack {
                    Button(action: { presentationMode.wrappedValue.dismiss() }) {
                        Image(systemName: "chevron.left")
                            .font(.title3)
                            .foregroundColor(primaryNeon)
                    }
                    Spacer()
                    Text("SIGN UP")
                        .font(.system(size: 14, weight: .bold, design: .monospaced))
                        .foregroundColor(textPrimary)
                    Spacer()
                    // Dummy spacer for structural alignment
                    Color.clear.frame(width: 24, height: 24)
                }
                .padding(.horizontal, 24)
                .padding(.top, 16)
                
                ScrollView {
                    VStack(alignment: .leading, spacing: 18) {
                        Text("FULL NAME")
                            .font(.system(size: 11, weight: .bold, design: .monospaced))
                            .foregroundColor(primaryNeon)
                        
                        TextField("Your name", text: $authViewModel.name)
                            .padding()
                            .background(surfaceDark)
                            .cornerRadius(10)
                            .foregroundColor(textPrimary)
                            .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.white.opacity(0.1), lineWidth: 1))
                        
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
                        
                        Text("CHOOSE PASSWORD")
                            .font(.system(size: 11, weight: .bold, design: .monospaced))
                            .foregroundColor(primaryNeon)
                        
                        SecureField("••••••", text: $authViewModel.password)
                            .padding()
                            .background(surfaceDark)
                            .cornerRadius(10)
                            .foregroundColor(textPrimary)
                            .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.white.opacity(0.1), lineWidth: 1))
                    }
                    .padding(.horizontal, 24)
                    .padding(.top, 10)
                }
                
                if let errorMessage = authViewModel.errorMessage {
                    Text(errorMessage)
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundColor(.red)
                        .padding(.horizontal, 24)
                        .multilineTextAlignment(.center)
                }
                
                Button(action: {
                    authViewModel.signup()
                }) {
                    HStack {
                        if authViewModel.isLoading {
                            ProgressView()
                                .progressViewStyle(CircularProgressViewStyle(tint: backgroundDark))
                        } else {
                            Text("CREATE ACCOUNT")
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
                .padding(.horizontal, 24)
                .padding(.bottom, 24)
            }
        }
        .navigationBarHidden(true)
    }
}
