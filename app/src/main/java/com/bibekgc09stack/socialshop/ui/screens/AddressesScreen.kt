package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.bibekgc09stack.socialshop.data.Address
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.components.AppHeader
import com.bibekgc09stack.socialshop.ui.components.EntranceBox
import com.bibekgc09stack.socialshop.ui.components.bouncyClick
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.SuccessGreen
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AddressesScreen(state: AppState) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        AppHeader(
            title = "Saved Addresses",
            subtitle = "${state.addresses.size} saved addresses",
            onBack = { state.showAddresses = false },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(state.addresses, key = { _, address -> address.line + address.pincode }) { index, address ->
                EntranceBox(index = index, modifier = Modifier.animateItem()) {
                    AddressCard(
                        address = address,
                        selected = state.selectedAddressIndex == index,
                        onClick = { state.selectedAddressIndex = index },
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Add new address", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                }
            }
        }
    }

    if (showAddDialog) {
        AddAddressDialog(
            onDismiss = { showAddDialog = false },
            onSave = { address ->
                state.addAddress(address)
                showAddDialog = false
            },
        )
    }
}

@Composable
fun AddressCard(address: Address, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) Color(0xFFE0E7FF) else Color.White,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 3.dp,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) PrimaryBlue else Color(0xFFE5E7EB),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClick { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) PrimaryBlue else Color.White)
                    .border(2.dp, PrimaryBlue, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color(0xFFE0E7FF),
                        shape = RoundedCornerShape(50.dp),
                    ) {
                        Text(
                            text = address.type,
                            color = PrimaryBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = address.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InkText)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = address.line, fontSize = 13.sp, color = TextGrey)
                Text(text = address.pincode, fontSize = 13.sp, color = TextGrey)
            }
            if (selected) {
                Text(text = "Default", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
            }
        }
    }
}

@Composable
fun AddAddressDialog(onDismiss: () -> Unit, onSave: (Address) -> Unit) {
    var name by remember { mutableStateOf("") }
    var line by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    val canSave = name.isNotBlank() && line.isNotBlank() && pin.length == 6

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(text = "Add new address", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = InkText)
                Spacer(modifier = Modifier.height(18.dp))
                AddressField(label = "Full name", value = name, onValueChange = { name = it }, placeholder = "e.g. Rahul Sharma")
                Spacer(modifier = Modifier.height(14.dp))
                AddressField(label = "Address (House no, Street, City)", value = line, onValueChange = { line = it }, placeholder = "e.g. H-10, MG Road, Delhi")
                Spacer(modifier = Modifier.height(14.dp))
                AddressField(
                    label = "Pincode",
                    value = pin,
                    onValueChange = { value -> if (value.length <= 6 && value.all { it.isDigit() }) pin = value },
                    placeholder = "110001",
                    isNumber = true,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = "Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                Address(
                                    name = name.trim(),
                                    line = line.trim(),
                                    pincode = pin.trim(),
                                    type = "Home",
                                )
                            )
                        },
                        enabled = canSave,
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    ) {
                        Text(text = "Save Address", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddressField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isNumber: Boolean = false,
) {
    Column {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextGrey)
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            color = Color(0xFFF7F7FB),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = if (isNumber) KeyboardType.Number else KeyboardType.Text),
                textStyle = TextStyle(color = InkText, fontSize = 15.sp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) {
                            Text(text = placeholder, color = TextGrey, fontSize = 15.sp)
                        }
                        inner()
                    }
                },
            )
        }
    }
}
