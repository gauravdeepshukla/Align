//
//  ForgotPasswordView.swift
//  Align
//

import SwiftUI

struct ForgotPasswordView: View {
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
                HStack {
                    Spacer()
                    Text("RECOVER KEY")
                        .font(.system(size: 14, weight: .bold, design: .monospaced))
                        .foregroundColor(textPrimary)
                    Spacer()
                }
                .padding(.top, 24)
                
                VStack(alignment: .leading, spacing: 18) {
                    Text("RECOVERY EMAIL")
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
                    
                    Text("We'll send you an encrypted password reset link to re-establish workspace synchronization credentials.")
                        .font(.system(size: 11))
                        .foregroundColor(textSecondary)
                }
                .padding(.horizontal, 24)
                
                if authViewModel.resetEmailSent {
                    VStack(spacing: 8) {
                        Image(systemName: "checkmark.circle.fill")
                            .font(.largeTitle)
                            .foregroundColor(.green)
                        Text("Reset Link Dispatched ✔")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(textPrimary)
                    }
                    .padding(.top, 10)
                }
                
                if let errorMessage = authViewModel.errorMessage {
                    Text(errorMessage)
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundColor(.red)
                        .padding(.horizontal, 24)
                }
                
                Spacer()
                
                Button(action: {
                    if authViewModel.resetEmailSent {
                        presentationMode.wrappedValue.dismiss()
                    } else {
                        authViewModel.resetPassword()
                    }
                }) {
                    Text(authViewModel.resetEmailSent ? "DISMISS" : "SEND RECOVERY PASS")
                        .font(.system(size: 14, weight: .bold, design: .monospaced))
                        .foregroundColor(backgroundDark)
                        .frame(maxWidth: .infinity)
                        .frame(height: 50)
                        .background(primaryNeon)
                        .cornerRadius(12)
                }
                .padding(.horizontal, 24)
                .padding(.bottom, 24)
            }
        }
    }
}
