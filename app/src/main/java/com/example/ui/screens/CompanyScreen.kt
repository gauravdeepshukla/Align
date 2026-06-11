package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Company
import com.example.ui.theme.*
import com.example.ui.viewmodel.NetworkingViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompanyScreen(viewModel: NetworkingViewModel) {
    val companies by viewModel.allCompanies.collectAsState(initial = emptyList())
    
    // States for creating a custom job vacancy
    var showVacancyForm by remember { mutableStateOf(false) }
    var jobTitle by remember { mutableStateOf("") }
    var jobLocation by remember { mutableStateOf("") }
    var jobSalary by remember { mutableStateOf("") }
    var jobSkills by remember { mutableStateOf("") }
    var jobDescription by remember { mutableStateOf("") }
    var jobStatusMessage by remember { mutableStateOf("") }

    // States for editing active company description
    var isEditingOrg by remember { mutableStateOf(false) }
    var newOrgName by remember { mutableStateOf(viewModel.myCompany) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Corporate Directory",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "Explore verified enterprise pages and recruitments.",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            
            // Org Admin Panel
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, PrimaryNeon.copy(alpha = 0.25f), RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF141416)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryNeon)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Your Managed Page: ${viewModel.myCompany}",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            TextButton(onClick = { isEditingOrg = !isEditingOrg }) {
                                Text(
                                    text = if (isEditingOrg) "Close" else "Edit Name",
                                    color = PrimaryNeon,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        if (isEditingOrg) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = viewModel.myCompany,
                                onValueChange = { viewModel.myCompany = it },
                                label = { Text("Managed Organization Name") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryNeon,
                                    unfocusedBorderColor = BorderNeon,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Administer actions for your managed group:",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Button to toggle Job Vacancy Form
                            Button(
                                onClick = { showVacancyForm = !showVacancyForm },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (showVacancyForm) Color(0xFF27272A) else SurfaceDark,
                                    contentColor = if (showVacancyForm) Color.LightGray else PrimaryNeon
                                ),
                                border = BorderStroke(1.dp, if (showVacancyForm) Color.DarkGray else BorderNeon),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showVacancyForm) Icons.Default.Close else Icons.Default.Add,
                                        contentDescription = "Post vacancies",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text("Vacancies", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.addFeedPost(
                                        text = "We are officially expanding! In ${viewModel.myCompany}, we prioritize direct peer alignment and clean product craft over redundant bureaucracy. Follow our official directory page for incoming recruitment rosters and updates.",
                                        achievementBadgeText = "NEW VENTURE",
                                        isCompany = true
                                    )
                                    jobStatusMessage = "Corporate announcement broadcasted successfully!"
                                },
                                modifier = Modifier.weight(1.1f),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = "Post announcements",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text("Broadcast Post", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Vacuum Recruiter Form
                        if (showVacancyForm) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = Color(0x1AFFFFFF))
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "POST VERIFIABLE VACANCY",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = jobTitle,
                                onValueChange = { jobTitle = it },
                                label = { Text("Job Vacancy Title") },
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryNeon, unfocusedBorderColor = BorderNeon, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = jobLocation,
                                    onValueChange = { jobLocation = it },
                                    label = { Text("Location") },
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryNeon, unfocusedBorderColor = BorderNeon, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                                )
                                OutlinedTextField(
                                    value = jobSalary,
                                    onValueChange = { jobSalary = it },
                                    label = { Text("Salary (Annual/Mo)") },
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryNeon, unfocusedBorderColor = BorderNeon, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                                )
                            }

                            OutlinedTextField(
                                value = jobSkills,
                                onValueChange = { jobSkills = it },
                                label = { Text("Required Skills (Comma separated)") },
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryNeon, unfocusedBorderColor = BorderNeon, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )

                            OutlinedTextField(
                                value = jobDescription,
                                onValueChange = { jobDescription = it },
                                label = { Text("Job Description & Scope") },
                                modifier = Modifier.fillMaxWidth().height(80.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryNeon, unfocusedBorderColor = BorderNeon, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (jobTitle.isNotBlank() && jobLocation.isNotBlank() && jobSalary.isNotBlank()) {
                                        viewModel.postCustomJob(
                                            title = jobTitle,
                                            location = jobLocation,
                                            salary = jobSalary,
                                            skills = jobSkills,
                                            description = jobDescription
                                        )
                                        jobStatusMessage = "Job vacancy '$jobTitle' published securely!"
                                        jobTitle = ""
                                        jobLocation = ""
                                        jobSalary = ""
                                        jobSkills = ""
                                        jobDescription = ""
                                        showVacancyForm = false
                                    } else {
                                        jobStatusMessage = "Please complete Title, Location, and Salary fields."
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(40.dp).testTag("post_vacancy_submit_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Publish Vacancy", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (jobStatusMessage.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = jobStatusMessage,
                                color = PrimaryNeon,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Organization Directory Header
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "REGISTERED ORGANIZATIONAL DIRECTORY",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            }

            // Company card listings
            items(companies) { company ->
                CompanyItemCard(company, onFollowToggle = { viewModel.toggleFollowCompany(company) })
            }
        }
    }
}

@Composable
fun CompanyItemCard(company: Company, onFollowToggle: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderNeon, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141416)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Colorized branding monogram placeholder
                val initials = if (company.name.length >= 2) company.name.substring(0, 2).uppercase() else company.name.uppercase()
                val brandColor = try {
                    Color(android.graphics.Color.parseColor(company.logoAccentColorHex))
                } catch (e: Exception) {
                    PrimaryNeon
                }

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(brandColor, Color.Black)
                            )
                        )
                        .border(1.dp, BorderNeon, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = company.name,
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (company.verifiedLogo) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryNeon),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Verified Organization",
                                    tint = BackgroundDark,
                                    modifier = Modifier.size(8.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = company.industry,
                        color = PrimaryNeon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Follow / Unfollow switch Button
                Button(
                    onClick = onFollowToggle,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (company.isFollowed) Color(0xFF27272A) else Color.White,
                        contentColor = if (company.isFollowed) Color.LightGray else Color.Black
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = if (company.isFollowed) "Following" else "Follow",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "${company.employeesCount} employees • HQ: ${company.headquarters}",
                color = TextSecondary,
                fontSize = 11.sp,
                style = TextStyle(fontWeight = FontWeight.Medium)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = company.about,
                color = Color(0xFFE2E8F0),
                fontSize = 12.sp,
                lineHeight = 17.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (company.website.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Website",
                        tint = TextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = company.website,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { /* Simulate Launch URL */ }
                    )
                }
            }
        }
    }
}
