package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DocumentCategory
import com.example.model.MockupScreen
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

@Composable
fun DocumentsScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val documents by viewModel.documents.collectAsState()
  val filterCategory by viewModel.documentFilter.collectAsState()

  var showAddDialog by remember { mutableStateOf(false) }
  var pendingUriString by remember { mutableStateOf("") }

  // Zero-permission Android Photo Picker per Google Play Policy
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      try {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
      } catch (_: Exception) {
        // Photo Picker URIs may only grant temporary access depending on Android version
      }
      pendingUriString = uri.toString()
      showAddDialog = true
    }
  }

  val filteredDocs = when (filterCategory) {
    DocumentCategory.ALL -> documents
    else -> documents.filter { it.category == filterCategory }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(AppBg)
      .padding(horizontal = 18.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    // Top Header: Back Arrow, Documents, (+) Add Button
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      IconButton(
        onClick = { viewModel.navigateTo(MockupScreen.HOME) },
        modifier = Modifier.testTag("documents_back_btn")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = TextDark
        )
      }

      Text(
        text = "Documents",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        modifier = Modifier.testTag("documents_title")
      )

      IconButton(
        onClick = {
          pendingUriString = ""
          showAddDialog = true
        },
        modifier = Modifier.testTag("documents_add_btn")
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(AppTealContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add Document",
            tint = AppTeal,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Filter Chips: All, Medical, Insurance
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      DocumentCategory.values().forEach { cat ->
        val isSelected = filterCategory == cat
        Surface(
          color = if (isSelected) AppTealContainer else Color.White,
          shape = RoundedCornerShape(20.dp),
          border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) AppTeal else AppBorder
          ),
          modifier = Modifier
            .clickable { viewModel.setDocumentFilter(cat) }
            .testTag("filter_doc_${cat.name.lowercase()}")
        ) {
          Text(
            text = cat.label,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) OnAppTealContainer else TextMuted,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    if (filteredDocs.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(
            modifier = Modifier
              .size(60.dp)
              .clip(CircleShape)
              .background(AppTealContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.FolderOpen,
              contentDescription = null,
              tint = AppTeal,
              modifier = Modifier.size(30.dp)
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "No documents saved yet",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Keep prescriptions, medical reports, and insurance records organized in one place.",
            fontSize = 13.sp,
            color = TextMuted,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(16.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = {
                pendingUriString = ""
                showAddDialog = true
              },
              colors = ButtonDefaults.buttonColors(containerColor = AppTeal),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.testTag("empty_docs_add_btn")
            ) {
              Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Add Record", fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
              onClick = {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp), tint = AppTeal)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Pick Photo", color = AppTeal, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(filteredDocs, key = { it.id }) { doc ->
          Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("document_item_${doc.id}")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              val (bgColor, iconTint, iconVector) = when {
                doc.fileType == "PDF" && doc.category == DocumentCategory.MEDICAL ->
                  Triple(Color(0xFFFEECEC), PdfRed, Icons.Default.Description)
                doc.category == DocumentCategory.INSURANCE ->
                  Triple(Color(0xFFEBF3FE), PolicyBlue, Icons.Default.Shield)
                else ->
                  Triple(Color(0xFFE8F7F2), PrescriptionGreen, Icons.Default.Image)
              }

              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(bgColor),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = iconVector,
                  contentDescription = null,
                  tint = iconTint,
                  modifier = Modifier.size(22.dp)
                )
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = doc.title,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = TextDark
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = doc.dateDisplay,
                  fontSize = 12.sp,
                  color = TextMuted
                )
              }

              IconButton(
                onClick = { viewModel.deleteDocument(doc.id) },
                modifier = Modifier.size(48.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.DeleteOutline,
                  contentDescription = "Delete Document",
                  tint = TextLight,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(24.dp))
        }
      }
    }
  }

  if (showAddDialog) {
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(DocumentCategory.MEDICAL) }
    var selectedFileType by remember {
      mutableStateOf(if (pendingUriString.isNotBlank()) "JPG" else "PDF")
    }
    var titleError by remember { mutableStateOf(false) }

    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = { Text("Add Family Document", fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = title,
            onValueChange = {
              title = it
              if (it.isNotBlank()) titleError = false
            },
            label = { Text("Document Title *") },
            placeholder = { Text("e.g. Health Insurance Policy, Prescription") },
            isError = titleError,
            supportingText = {
              if (titleError) Text("Please enter a document title")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )

          if (pendingUriString.isNotBlank()) {
            Surface(
              color = GreenBadgeBg,
              shape = RoundedCornerShape(8.dp)
            ) {
              Text(
                text = "Photo selected from device ✓",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = GreenBadgeText,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
              )
            }
          }

          Text("Category", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(DocumentCategory.MEDICAL, DocumentCategory.INSURANCE).forEach { cat ->
              FilterChip(
                selected = selectedCategory == cat,
                onClick = { selectedCategory = cat },
                label = { Text(cat.label) }
              )
            }
          }

          Text("Format", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("PDF", "JPG").forEach { fmt ->
              FilterChip(
                selected = selectedFileType == fmt,
                onClick = { selectedFileType = fmt },
                label = { Text(fmt) }
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (title.isBlank()) {
              titleError = true
            } else {
              viewModel.addDocument(
                title = title,
                category = selectedCategory,
                fileType = selectedFileType,
                uriString = pendingUriString
              )
              showAddDialog = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = AppTeal)
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }
}
