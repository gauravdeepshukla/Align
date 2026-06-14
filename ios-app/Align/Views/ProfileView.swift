//
//  ProfileView.swift
//  Align
//

import SwiftUI

struct ProfileView: View {
    @ObservedObject var profileViewModel: ProfileViewModel
    @EnvironmentObject var authViewModel: AuthViewModel
    
    @State private var isEditing = false
    @State private var editableName = ""
    @State private var editableHeadline = ""
    @State private var editableBio = ""
    
    // Form dummy values
    @State private var showPhotoPicker = false
    @State private var showResumePicker = false
    
    let backgroundDark = Color(red: 10/255, green: 10/255, blue: 11/255)
    let surfaceDark = Color(red: 18/255, green: 18/255, blue: 20/255)
    let primaryNeon = Color(red: 195/255, green: 255/255, blue: 46/255)
    let textPrimary = Color(red: 244/255, green: 244/255, blue: 246/255)
    let textSecondary = Color(red: 160/255, green: 165/255, blue: 181/255)
    let accentEmerald = Color(red: 16/255, green: 185/255, blue: 129/255)
    
    // Pro member status
    @State private var isProSubscribed = false
    
    var body: some View {
        ZStack {
            backgroundDark.edgesIgnoringSafeArea(.all)
            
            VStack {
                // Header Profile Bar
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("MY PREMIUM PROFILE")
                            .font(.system(size: 14, weight: .black, design: .monospaced))
                            .foregroundColor(primaryNeon)
                        Text("PORTFOLIO & SYSTEM DECK CREDENTIALS")
                            .font(.system(size: 8, weight: .bold))
                            .foregroundColor(textSecondary)
                    }
                    Spacer()
                    
                    Button(action: {
                        if isEditing {
                            profileViewModel.saveProfile(name: editableName, headline: editableHeadline, bio: editableBio)
                        } else {
                            if let prof = profileViewModel.profile {
                                editableName = prof.name
                                editableHeadline = prof.headline
                                editableBio = prof.bio
                            }
                        }
                        isEditing.toggle()
                    }) {
                        Text(isEditing ? "SAVE" : "EDIT")
                            .font(.system(size: 11, weight: .bold, design: .monospaced))
                            .foregroundColor(backgroundDark)
                            .padding(.horizontal, 16)
                            .padding(.vertical, 8)
                            .background(primaryNeon)
                            .cornerRadius(8)
                    }
                }
                .padding(.horizontal, 24)
                .padding(.top, 16)
                
                if profileViewModel.isLoading {
                    ProgressView()
                        .progressViewStyle(CircularProgressViewStyle(tint: primaryNeon))
                        .padding(.top, 50)
                }
                
                ScrollView {
                    VStack(spacing: 20) {
                        
                        // Action/Status Message banner Alert
                        if let statusMsg = profileViewModel.statusMessage {
                            Text(statusMsg)
                                .font(.system(size: 12, weight: .bold))
                                .foregroundColor(primaryNeon)
                                .padding()
                                .frame(maxWidth: .infinity)
                                .background(surfaceDark)
                                .cornerRadius(12)
                                .overlay(RoundedRectangle(cornerRadius: 12).stroke(primaryNeon.opacity(0.3), lineWidth: 1))
                                .padding(.horizontal, 24)
                        }
                        
                        // Header Profile Photo & Title Card Panel
                        if let prof = profileViewModel.profile {
                            VStack(spacing: 12) {
                                Button(action: { showPhotoPicker = true }) {
                                    ZStack {
                                        if let photoUrl = prof.profilePhotoUrl, let url = URL(string: photoUrl) {
                                            AsyncImage(url: url) { image in
                                                image.resizable()
                                                    .aspectRatio(contentMode: .fill)
                                            } placeholder: {
                                                Color.surfaceDarkMock
                                            }
                                            .frame(width: 90, height: 90)
                                            .clipShape(Circle())
                                        } else {
                                            Image(systemName: "person.crop.circle.fill")
                                                .font(.system(size: 90))
                                                .foregroundColor(textSecondary)
                                        }
                                        
                                        // Edit Layer
                                        Circle()
                                            .fill(Color.black.opacity(0.4))
                                            .frame(width: 90, height: 90)
                                        Image(systemName: "camera")
                                            .foregroundColor(.white)
                                    }
                                }
                                
                                if isEditing {
                                    VStack(spacing: 10) {
                                        TextField("Name", text: $editableName)
                                            .padding()
                                            .background(backgroundDark)
                                            .cornerRadius(8)
                                            .foregroundColor(textPrimary)
                                        
                                        TextField("Headline", text: $editableHeadline)
                                            .padding()
                                            .background(backgroundDark)
                                            .cornerRadius(8)
                                            .foregroundColor(textPrimary)
                                    }
                                    .padding(.horizontal, 16)
                                } else {
                                    Text(prof.name)
                                        .font(.system(size: 20, weight: .bold))
                                        .foregroundColor(textPrimary)
                                    
                                    Text(prof.headline)
                                        .font(.system(size: 13, weight: .bold, design: .monospaced))
                                        .foregroundColor(primaryNeon)
                                }
                            }
                            .padding()
                            .frame(maxWidth: .infinity)
                            .background(surfaceDark)
                            .cornerRadius(16)
                            .padding(.horizontal, 24)
                            
                            // PREMIUM MEMBERSHIP PRO UPGRADE CALLOUT
                            VStack(alignment: .leading, spacing: 14) {
                                HStack {
                                    Image(systemName: "star.fill")
                                        .foregroundColor(primaryNeon)
                                        .font(.title3)
                                    VStack(alignment: .leading, spacing: 2) {
                                        Text("ALIGN PRO SUBSCRIPTION")
                                            .font(.system(size: 12, weight: .bold))
                                            .foregroundColor(textPrimary)
                                        Text("Unlock limitless matchmaking, system badge decals, & direct reviews.")
                                            .font(.system(size: 10))
                                            .foregroundColor(textSecondary)
                                    }
                                }
                                
                                Button(action: {
                                    isProSubscribed = true
                                    profileViewModel.statusMessage = "Align Pro Pack Activated successfully! 🚀"
                                }) {
                                    Text(isProSubscribed ? "PRO LEVEL ENABLED ✔" : "UPGRADE FOR $19.99/MO")
                                        .font(.system(size: 11, weight: .bold, design: .monospaced))
                                        .foregroundColor(backgroundDark)
                                        .frame(maxWidth: .infinity)
                                        .frame(height: 38)
                                        .background(isProSubscribed ? accentEmerald : primaryNeon)
                                        .cornerRadius(8)
                                }
                            }
                            .padding()
                            .background(surfaceDark)
                            .cornerRadius(16)
                            .overlay(RoundedRectangle(cornerRadius: 16).stroke(primaryNeon, lineWidth: 1))
                            .padding(.horizontal, 24)
                            
                            // Editable Bio Card Container
                            VStack(alignment: .leading, spacing: 10) {
                                Text("SYSTEM ARCHITECTURE BIO")
                                    .font(.system(size: 11, weight: .bold, design: .monospaced))
                                    .foregroundColor(primaryNeon)
                                
                                if isEditing {
                                    TextEditor(text: $editableBio)
                                        .frame(height: 100)
                                        .padding(8)
                                        .background(backgroundDark)
                                        .cornerRadius(8)
                                        .foregroundColor(textPrimary)
                                } else {
                                    Text(prof.bio)
                                        .font(.system(size: 13))
                                        .foregroundColor(textPrimary)
                                        .lineLimit(nil)
                                }
                            }
                            .padding()
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .background(surfaceDark)
                            .cornerRadius(16)
                            .padding(.horizontal, 24)
                            
                            // RESUME ATTACHMENT CARD PANEL
                            VStack(alignment: .leading, spacing: 12) {
                                Text("RESUME INDEX FILE")
                                    .font(.system(size: 11, weight: .bold, design: .monospaced))
                                    .foregroundColor(primaryNeon)
                                
                                if let rName = prof.resumeName {
                                    HStack {
                                        Image(systemName: "doc.text.fill")
                                            .foregroundColor(primaryNeon)
                                        Text(rName)
                                            .font(.system(size: 13, weight: .bold))
                                            .foregroundColor(textPrimary)
                                        Spacer()
                                        Image(systemName: "checkmark.circle.fill")
                                            .foregroundColor(.green)
                                    }
                                    .padding()
                                    .background(backgroundDark)
                                    .cornerRadius(10)
                                } else {
                                    Text("No resume index discovered in secure cloud backend yet.")
                                        .font(.system(size: 11))
                                        .foregroundColor(textSecondary)
                                }
                                
                                Button(action: { showResumePicker = true }) {
                                    Text("UPLOAD EXPERT RESUME")
                                        .font(.system(size: 11, weight: .bold, design: .monospaced))
                                        .foregroundColor(primaryNeon)
                                        .frame(maxWidth: .infinity)
                                        .frame(height: 40)
                                        .background(backgroundDark)
                                        .cornerRadius(10)
                                        .overlay(RoundedRectangle(cornerRadius: 10).stroke(primaryNeon.opacity(0.3), lineWidth: 1))
                                }
                            }
                            .padding()
                            .background(surfaceDark)
                            .cornerRadius(16)
                            .padding(.horizontal, 24)
                            
                            // LOGOUT / SYSTEM DELETE ACTIONS
                            VStack(spacing: 12) {
                                Button(action: {
                                    authViewModel.logout()
                                }) {
                                    Text("DISCONNECT SESSION LOGOUT")
                                        .font(.system(size: 11, weight: .bold, design: .monospaced))
                                        .foregroundColor(.red)
                                        .frame(maxWidth: .infinity)
                                        .frame(height: 45)
                                        .background(surfaceDark)
                                        .cornerRadius(10)
                                        .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.red.opacity(0.3), lineWidth: 1))
                                }
                                
                                Button(action: {
                                    authViewModel.deleteAccount()
                                }) {
                                    Text("CRITICAL: ERASE & PURGE ACCOUNT")
                                        .font(.system(size: 10, weight: .bold, design: .monospaced))
                                        .foregroundColor(.red)
                                }
                                .padding(.top, 8)
                            }
                            .padding(.horizontal, 24)
                            .padding(.vertical, 20)
                        }
                    }
                }
            }
        }
        .actionSheet(isPresented: $showPhotoPicker) {
            ActionSheet(title: Text("Modify Profile Photo"), buttons: [
                .default(Text("Simulate Camera/Gallery Capture"), action: {
                    profileViewModel.uploadPhoto(data: Data())
                }),
                .cancel()
            ])
        }
        .sheet(isPresented: $showResumePicker) {
            ResumeMockPicker(onPick: { fileName in
                profileViewModel.uploadResume(fileName: fileName, data: Data())
            })
        }
        .onAppear {
            if profileViewModel.profile == nil {
                profileViewModel.loadProfile()
            }
        }
    }
}

struct ResumeMockPicker: View {
    @Environment(\.presentationMode) var presentationMode
    var onPick: (String) -> Void
    
    let backgroundDark = Color(red: 10/255, green: 10/255, blue: 11/255)
    let surfaceDark = Color(red: 18/255, green: 18/255, blue: 20/255)
    let primaryNeon = Color(red: 195/255, green: 255/255, blue: 46/255)
    
    var body: some View {
        ZStack {
            backgroundDark.edgesIgnoringSafeArea(.all)
            
            VStack(spacing: 20) {
                Text("CHOOSE SAMPLE RESUME")
                    .font(.system(size: 14, weight: .bold, design: .monospaced))
                    .foregroundColor(.white)
                    .padding(.top, 24)
                
                VStack(spacing: 12) {
                    Button(action: {
                        onPick("alex_dev_android_ios.pdf")
                        presentationMode.wrappedValue.dismiss()
                    }) {
                        Text("alex_dev_android_ios.pdf")
                            .foregroundColor(primaryNeon)
                            .padding()
                            .frame(maxWidth: .infinity)
                            .background(surfaceDark)
                            .cornerRadius(10)
                    }
                    
                    Button(action: {
                        onPick("systems_architect_portfolio.docx")
                        presentationMode.wrappedValue.dismiss()
                    }) {
                        Text("systems_architect_portfolio.docx")
                            .foregroundColor(primaryNeon)
                            .padding()
                            .frame(maxWidth: .infinity)
                            .background(surfaceDark)
                            .cornerRadius(10)
                    }
                }
                .padding(.horizontal, 24)
                
                Spacer()
            }
        }
    }
}
