package com.infravo.bhaktmilan.ui.screens.onboarding

import android.widget.Toast
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.colorResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.infravo.bhaktmilan.R
import com.infravo.bhaktmilan.data.remote.response.MasterItem
import com.infravo.bhaktmilan.ui.model.OnboardingFormData
import com.infravo.bhaktmilan.ui.viewmodel.OnboardingViewModel



@Composable
fun OnboardingScreen(
    onSuccess: () -> Unit,
    initialForm: OnboardingFormData? = null,
    isEditMode: Boolean = false,
    viewModel: OnboardingViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var form by remember(initialForm) {
        mutableStateOf(
            initialForm ?: OnboardingFormData()
        )
    }

    var validationError by remember {
        mutableStateOf<String?>(null)
    }

    // ==========================================
    // Load dependent data for edit mode
    // ==========================================

    LaunchedEffect(initialForm) {

        initialForm?.country?.let { countryId ->
            viewModel.loadStates(countryId)
        }

        initialForm?.state?.let { stateId ->
            viewModel.loadCities(stateId)
        }
    }

    // ==========================================
    // Success
    // ==========================================

    LaunchedEffect(uiState.isCreated) {

        if (uiState.isCreated) {

            viewModel.clearCreatedState()

            onSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.bhaktmilan_cream))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ==========================================
        // TOP HERO
        // ==========================================

        ProfileFormHeader(
            isEditMode = isEditMode
        )

        // ==========================================
        // LOADING
        // ==========================================

        if (uiState.isLoading) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorResource(R.color.bhaktmilan_surface)
                ),
                border = BorderStroke(
                    1.dp,
                    colorResource(R.color.bhaktmilan_divider_soft)
                )
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = colorResource(R.color.bhaktmilan_burgundy)
                    )
                }
            }
        }

        // ==========================================
        // API ERROR
        // ==========================================

        uiState.error?.let { message ->

            ErrorCard(
                message = message
            )
        }

        // ==========================================
        // VALIDATION ERROR
        // ==========================================

        validationError?.let { message ->

            ErrorCard(
                message = message
            )
        }

        // ==========================================
        // PERSONAL DETAILS
        // ==========================================

        FormSectionCard(
            number = "01",
            title = "Personal Details",
            subtitle = "Tell us the basic details about yourself"
        ) {

            MasterDropdown(
                label = "Profile Managed By *",
                items = uiState.profileManagedBy,
                selectedId = form.profileManagedBy,
                onSelected = {

                    validationError = null

                    form = form.copy(
                        profileManagedBy = it
                    )
                }
            )

            MasterDropdown(
                label = "Gender *",
                items = uiState.genders,
                selectedId = form.gender,
                onSelected = {

                    validationError = null

                    form = form.copy(
                        gender = it
                    )
                }
            )

            InputField(
                label = "Full Name *",
                value = form.fullName,
                onChange = {

                    validationError = null

                    form = form.copy(
                        fullName = it
                    )
                }
            )

            InputField(
                label = "Date of Birth *",
                value = form.dateOfBirth,
                onChange = {
                    validationError = null
                    form = form.copy(
                        dateOfBirth = it
                    )
                },
                placeholder = "YYYY-MM-DD"
            )

            Text(
                text = "Enter date in YYYY-MM-DD format (e.g. 1998-05-15)",
                color = colorResource(R.color.bhaktmilan_text_secondary),
                style = MaterialTheme.typography.bodySmall
            )

            MasterDropdown(
                label = "Blood Group *",
                items = uiState.bloodGroups,
                selectedId = form.bloodGroup,
                onSelected = {

                    validationError = null

                    form = form.copy(
                        bloodGroup = it
                    )
                }
            )

            MasterDropdown(
                label = "Marital Status *",
                items = uiState.maritalStatuses,
                selectedId = form.maritalStatus,
                onSelected = {

                    validationError = null

                    form = form.copy(
                        maritalStatus = it
                    )
                }
            )
        }

        // ==========================================
        // CONTACT & LOCATION
        // ==========================================

        FormSectionCard(
            number = "02",
            title = "Contact & Location",
            subtitle = "Where are you currently based?"
        ) {

            MasterDropdown(
                label = "Country *",
                items = uiState.countries,
                selectedId = form.country,
                onSelected = { countryId ->

                    validationError = null

                    form = form.copy(
                        country = countryId,
                        state = null,
                        city = null
                    )

                    viewModel.loadStates(countryId)
                }
            )

            MasterDropdown(
                label = "State *",
                items = uiState.states,
                selectedId = form.state,
                onSelected = { stateId ->

                    validationError = null

                    form = form.copy(
                        state = stateId,
                        city = null
                    )

                    viewModel.loadCities(stateId)
                }
            )

            MasterDropdown(
                label = "City *",
                items = uiState.cities,
                selectedId = form.city,
                onSelected = {

                    validationError = null

                    form = form.copy(
                        city = it
                    )
                }
            )

            InputField(
                label = "WhatsApp Number *",
                value = form.whatsappNumber,
                onChange = {
                    validationError = null
                    form = form.copy(
                        whatsappNumber = it
                    )
                }
            )
        }

        // ==========================================
        // PHYSICAL & LIFESTYLE
        // ==========================================

        FormSectionCard(
            number = "03",
            title = "Physical & Lifestyle",
            subtitle = "Help your profile feel more complete"
        ) {

            InputField(
                label = "Height (cm)",
                value = form.heightCm,
                onChange = {

                    form = form.copy(
                        heightCm = it
                    )
                }
            )

            InputField(
                label = "Weight (kg)",
                value = form.weightKg,
                onChange = {

                    form = form.copy(
                        weightKg = it
                    )
                }
            )

            MasterDropdown(
                label = "Diet Preference *",
                items = uiState.dietPreferences,
                selectedId = form.dietPreference,
                onSelected = {

                    validationError = null

                    form = form.copy(
                        dietPreference = it
                    )
                }
            )

            MasterDropdown(
                label = "Disability *",
                items = uiState.disabilities,
                selectedId = form.disability,
                onSelected = {

                    validationError = null

                    form = form.copy(
                        disability = it
                    )
                }
            )
        }

        // ==========================================
        // RELIGIOUS INFORMATION
        // ==========================================

        FormSectionCard(
            number = "04",
            title = "Religious Information",
            subtitle = "Share your spiritual and community background"
        ) {

            InputField(
                label = "Sampraday",
                value = form.sampraday,
                onChange = {

                    form = form.copy(
                        sampraday = it
                    )
                }
            )

            InputField(
                label = "Guru Name",
                value = form.guruName,
                onChange = {

                    form = form.copy(
                        guruName = it
                    )
                }
            )

            InputField(
                label = "Caste",
                value = form.caste,
                onChange = {

                    form = form.copy(
                        caste = it
                    )
                }
            )

            InputField(
                label = "Sub Caste",
                value = form.subCaste,
                onChange = {

                    form = form.copy(
                        subCaste = it
                    )
                }
            )

            InputField(
                label = "Gotra",
                value = form.gotra,
                onChange = {

                    form = form.copy(
                        gotra = it
                    )
                }
            )
        }

        // ==========================================
        // HOROSCOPE
        // ==========================================

        FormSectionCard(
            number = "05",
            title = "Horoscope",
            subtitle = "Optional details for compatibility"
        ) {

            InputField(
                label = "Nakshatra",
                value = form.nakshatra,
                onChange = {

                    form = form.copy(
                        nakshatra = it
                    )
                }
            )

            InputField(
                label = "Zodiac",
                value = form.zodiac,
                onChange = {

                    form = form.copy(
                        zodiac = it
                    )
                }
            )

            BooleanDropdown(
                label = "Manglik",
                selected = form.manglik,
                onSelected = {

                    form = form.copy(
                        manglik = it
                    )
                }
            )

            InputField(
                label = "Birth Place",
                value = form.birthPlace,
                onChange = {

                    form = form.copy(
                        birthPlace = it
                    )
                }
            )
        }

        // ==========================================
        // EDUCATION & CAREER
        // ==========================================

        FormSectionCard(
            number = "06",
            title = "Education & Career",
            subtitle = "Tell potential matches about your professional life"
        ) {

            InputField(
                label = "Education",
                value = form.education,
                onChange = {

                    form = form.copy(
                        education = it
                    )
                }
            )

            InputField(
                label = "Occupation",
                value = form.occupation,
                onChange = {

                    form = form.copy(
                        occupation = it
                    )
                }
            )

            InputField(
                label = "Annual Income",
                value = form.annualIncome,
                onChange = {

                    form = form.copy(
                        annualIncome = it
                    )
                }
            )
        }

        // ==========================================
        // FAMILY
        // ==========================================

        FormSectionCard(
            number = "07",
            title = "Family Information",
            subtitle = "A little about your family"
        ) {

            InputField(
                label = "Father Name",
                value = form.fatherName,
                onChange = {

                    form = form.copy(
                        fatherName = it
                    )
                }
            )

            InputField(
                label = "Father Occupation",
                value = form.fatherOccupation,
                onChange = {

                    form = form.copy(
                        fatherOccupation = it
                    )
                }
            )

            InputField(
                label = "Mother Name",
                value = form.motherName,
                onChange = {

                    form = form.copy(
                        motherName = it
                    )
                }
            )

            InputField(
                label = "Married Brothers",
                value = form.marriedBrothers?.toString() ?: "",
                onChange = {

                    form = form.copy(
                        marriedBrothers = it.toIntOrNull()
                    )
                }
            )

            InputField(
                label = "Married Sisters",
                value = form.marriedSisters?.toString() ?: "",
                onChange = {

                    form = form.copy(
                        marriedSisters = it.toIntOrNull()
                    )
                }
            )

            InputField(
                label = "Unmarried Brothers",
                value = form.unmarriedBrothers?.toString() ?: "",
                onChange = {

                    form = form.copy(
                        unmarriedBrothers = it.toIntOrNull()
                    )
                }
            )

            InputField(
                label = "Unmarried Sisters",
                value = form.unmarriedSisters?.toString() ?: "",
                onChange = {

                    form = form.copy(
                        unmarriedSisters = it.toIntOrNull()
                    )
                }
            )

            BooleanDropdown(
                label = "Family also Satsangi?",
                selected = form.familyIsSatsangi,
                onSelected = {

                    form = form.copy(
                        familyIsSatsangi = it
                    )
                }
            )
        }

        // ==========================================
        // OTHER
        // ==========================================

        FormSectionCard(
            number = "08",
            title = "Other Details",
            subtitle = "A few additional details"
        ) {

            InputField(
                label = "Mother Tongue",
                value = form.motherTongue,
                onChange = {

                    form = form.copy(
                        motherTongue = it
                    )
                }
            )
        }

        // ==========================================
        // ABOUT YOURSELF
        // ==========================================

        FormSectionCard(
            number = "09",
            title = "About Yourself",
            subtitle = "Let your personality speak for itself"
        ) {

            OutlinedTextField(
                value = form.aboutMe,
                onValueChange = {

                    form = form.copy(
                        aboutMe = it
                    )
                },
                label = {
                    Text("About Yourself (max 250 words)")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(
                        min = 150.dp
                    ),
                maxLines = 8,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorResource(R.color.bhaktmilan_burgundy),
                    unfocusedBorderColor = colorResource(R.color.bhaktmilan_border),
                    focusedLabelColor = colorResource(R.color.bhaktmilan_burgundy),
                    unfocusedLabelColor = colorResource(R.color.bhaktmilan_text_secondary),
                    cursorColor = colorResource(R.color.bhaktmilan_burgundy),
                    focusedContainerColor = colorResource(R.color.bhaktmilan_surface),
                    unfocusedContainerColor = colorResource(R.color.bhaktmilan_surface)
                )
            )
        }

        // ==========================================
        // SUBMIT AREA
        // ==========================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.bhaktmilan_surface)
            ),
            border = BorderStroke(
                1.dp,
                colorResource(R.color.bhaktmilan_divider_soft)
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = if (isEditMode) {
                        "Ready to update your profile?"
                    } else {
                        "Ready to complete your profile?"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = colorResource(R.color.bhaktmilan_text)
                )

                Text(
                    text = if (isEditMode) {
                        "Review your details and save the latest changes."
                    } else {
                        "Complete your details to make your profile more meaningful."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.bhaktmilan_text_secondary)
                )

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !uiState.isSubmitting,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.bhaktmilan_burgundy),
                        contentColor = Color.White,
                        disabledContainerColor = colorResource(R.color.bhaktmilan_burgundy).copy(
                            alpha = 0.5f
                        ),
                        disabledContentColor = Color.White
                    ),
                    onClick = {

                        validationError =
                            validateRequiredFields(form)

                        if (validationError == null) {

                            if (isEditMode) {

                                viewModel.updateProfile(form)

                            } else {

                                viewModel.createProfile(form)
                            }

                        } else {

                            Toast.makeText(
                                context,
                                validationError,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                ) {

                    if (uiState.isSubmitting) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )

                    } else {

                        Text(
                            text = if (isEditMode) {
                                "Save Changes"
                            } else {
                                "Complete Profile"
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = "Bhakt Milan • Devotion meets destiny",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorResource(R.color.bhaktmilan_text_muted)
                )
            }
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )
    }
}


// ==========================================
// PREMIUM PROFILE HEADER
// ==========================================

@Composable
private fun ProfileFormHeader(
    isEditMode: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        colorResource(R.color.bhaktmilan_burgundy),
                        colorResource(R.color.bhaktmilan_accent),
                        colorResource(R.color.bhaktmilan_burgundy_dark)
                    )
                )
            )
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colorResource(R.color.bhaktmilan_cream))
                    .border(
                        1.dp,
                        colorResource(R.color.bhaktmilan_border),
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = "BhaktMilan logo",
                    modifier = Modifier.size(42.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Text(
                text = "BhaktMilan",
                color = colorResource(R.color.bhaktmilan_gold_soft),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = if (isEditMode) "PROFILE" else "WELCOME",
                color = Color.White.copy(alpha = 0.82f),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Text(
            text = if (isEditMode) "Your profile,\nyour story." else "Let your story\nbegin here.",
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                lineHeight = MaterialTheme.typography.headlineMedium.lineHeight
            )
        )

        Text(
            text = if (isEditMode) {
                "Keep your details up to date and make your profile shine."
            } else {
                "Share a little about yourself and take the first step towards a meaningful connection."
            },
            color = Color.White.copy(alpha = 0.86f),
            style = MaterialTheme.typography.bodyMedium
        )

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.12f))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colorResource(R.color.bhaktmilan_gold))
            )
            Text(
                text = "A thoughtful profile starts with you",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}


// ==========================================
// PREMIUM FORM SECTION CARD
// ==========================================

@Composable
private fun FormSectionCard(
    number: String,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = colorResource(R.color.bhaktmilan_border),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.bhaktmilan_surface)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    colorResource(R.color.bhaktmilan_burgundy),
                                    colorResource(R.color.bhaktmilan_accent)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = number,
                        color = colorResource(R.color.bhaktmilan_gold_soft),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorResource(R.color.bhaktmilan_text)
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.bhaktmilan_text_secondary)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                colorResource(R.color.bhaktmilan_gold),
                                colorResource(R.color.bhaktmilan_divider_soft),
                                Color.Transparent
                            )
                        )
                    )
            )

            content()
        }
    }
}


// ==========================================
// PREMIUM ERROR CARD
// ==========================================

@Composable
private fun ErrorCard(
    message: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.bhaktmilan_error_background))
            .border(
                1.dp,
                colorResource(R.color.bhaktmilan_error_border),
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "!",
            color = colorResource(R.color.bhaktmilan_error_icon),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = message,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = colorResource(R.color.bhaktmilan_error_text)
        )
    }
}

// ==========================================
// Required Validation
// ==========================================

private fun validateRequiredFields(
    form: OnboardingFormData
): String? {

    if (form.fullName.isBlank()) {
        return "Full Name is required."
    }

    if (form.gender == null) {
        return "Gender is required."
    }

    if (form.dateOfBirth.isBlank()) {
        return "Date of Birth is required."
    }

    if (!isValidDateOfBirth(form.dateOfBirth)) {
        return "Invalid Date of Birth. Use YYYY-MM-DD format (e.g. 1998-05-15)."
    }

    if (form.bloodGroup == null) {
        return "Blood Group is required."
    }

    if (form.maritalStatus == null) {
        return "Marital Status is required."
    }

    if (form.country == null) {
        return "Country is required."
    }

    if (form.state == null) {
        return "State is required."
    }

    if (form.city == null) {
        return "City is required."
    }

    if (form.whatsappNumber.isBlank()) {
        return "WhatsApp Number is required."
    }

    if (form.disability == null) {
        return "Disability is required."
    }

    if (form.dietPreference == null) {
        return "Diet Preference is required."
    }

    if (form.profileManagedBy == null) {
        return "Profile Managed By is required."
    }



    return null
}


// ==========================================
// DATE OF BIRTH VALIDATION
// Expected format: YYYY-MM-DD
// ==========================================

private fun isValidDateOfBirth(value: String): Boolean {
    if (!value.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
        return false
    }

    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }

        val position = ParsePosition(0)
        val parsedDate = formatter.parse(value, position)

        // Ensure the entire input was parsed and the date is not in the future.
        if (parsedDate == null || position.index != value.length) {
            return false
        }

        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        !parsedDate.after(today.time)
    } catch (_: Exception) {
        false
    }
}


// ==========================================
// PREMIUM TEXT INPUT
// ==========================================

@Composable
fun InputField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        placeholder = {
            placeholder?.let { Text(it) }
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colorResource(R.color.bhaktmilan_burgundy),
            unfocusedBorderColor = colorResource(R.color.bhaktmilan_input_border),
            focusedLabelColor = colorResource(R.color.bhaktmilan_burgundy),
            unfocusedLabelColor = colorResource(R.color.bhaktmilan_text_secondary),
            cursorColor = colorResource(R.color.bhaktmilan_burgundy),
            focusedContainerColor = colorResource(R.color.bhaktmilan_surface),
            unfocusedContainerColor = colorResource(R.color.bhaktmilan_surface)
        )
    )
}


// ==========================================
// PREMIUM MASTER DROPDOWN
// ==========================================

@Composable
fun MasterDropdown(
    label: String,
    items: List<MasterItem>,
    selectedId: Int?,
    onSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedName = items.firstOrNull { it.id == selectedId }?.name ?: ""

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorResource(R.color.bhaktmilan_burgundy),
                unfocusedBorderColor = colorResource(R.color.bhaktmilan_input_border),
                focusedLabelColor = colorResource(R.color.bhaktmilan_burgundy),
                unfocusedLabelColor = colorResource(R.color.bhaktmilan_text_secondary),
                cursorColor = colorResource(R.color.bhaktmilan_burgundy),
                focusedContainerColor = colorResource(R.color.bhaktmilan_surface),
                unfocusedContainerColor = colorResource(R.color.bhaktmilan_surface)
            ),
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Text(
                        text = if (expanded) "⌃" else "⌄",
                        color = colorResource(R.color.bhaktmilan_burgundy),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            containerColor = colorResource(R.color.bhaktmilan_surface),
            tonalElevation = 4.dp,
            shadowElevation = 10.dp,
            shape = RoundedCornerShape(16.dp)
        ) {
            items.forEach { item ->
                val isSelected = item.id == selectedId
                DropdownMenuItem(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    text = {
                        Text(
                            text = item.name,
                            color = if (isSelected) colorResource(R.color.bhaktmilan_burgundy) else colorResource(R.color.bhaktmilan_text),
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    trailingIcon = {
                        if (isSelected) {
                            Text(
                                text = "✓",
                                color = colorResource(R.color.bhaktmilan_gold),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    onClick = {
                        onSelected(item.id)
                        expanded = false
                    }
                )
            }
        }
    }
}


// ==========================================
// PREMIUM BOOLEAN DROPDOWN
// ==========================================

@Composable
fun BooleanDropdown(
    label: String,
    selected: Boolean?,
    onSelected: (Boolean) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedText = when (selected) {
        true -> "Yes"
        false -> "No"
        null -> ""
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorResource(R.color.bhaktmilan_burgundy),
                unfocusedBorderColor = colorResource(R.color.bhaktmilan_input_border),
                focusedLabelColor = colorResource(R.color.bhaktmilan_burgundy),
                unfocusedLabelColor = colorResource(R.color.bhaktmilan_text_secondary),
                cursorColor = colorResource(R.color.bhaktmilan_burgundy),
                focusedContainerColor = colorResource(R.color.bhaktmilan_surface),
                unfocusedContainerColor = colorResource(R.color.bhaktmilan_surface)
            ),
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Text(
                        text = "⌄",
                        color = colorResource(R.color.bhaktmilan_burgundy),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colorResource(R.color.bhaktmilan_surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            DropdownMenuItem(
                text = { Text("Yes", color = colorResource(R.color.bhaktmilan_text)) },
                onClick = {
                    onSelected(true)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("No", color = colorResource(R.color.bhaktmilan_text)) },
                onClick = {
                    onSelected(false)
                    expanded = false
                }
            )
        }
    }
}


// ==========================================
// GOLD COLOR HELPER
// ==========================================

@Composable
private fun PremiumGoldDarkSafe(): Color {
    return colorResource(R.color.bhaktmilan_gold)
}