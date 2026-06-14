//
//  AppIcon.swift
//  Align
//

import SwiftUI

struct AppIcon: View {
    let backgroundDark = Color(red: 10/255, green: 10/255, blue: 11/255)
    let primaryNeon = Color(red: 195/255, green: 255/255, blue: 46/255)
    
    var body: some View {
        ZStack {
            backgroundDark
            
            VStack(spacing: 4) {
                Text("A")
                    .font(.system(size: 140, weight: .black, design: .monospaced))
                    .foregroundColor(primaryNeon)
                    .tracking(-4)
                
                Rectangle()
                    .fill(primaryNeon)
                    .frame(width: 80, height: 6)
            }
        }
        .frame(width: 512, height: 512)
    }
}
