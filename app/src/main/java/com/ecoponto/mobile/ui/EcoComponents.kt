package com.ecoponto.mobile.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ecoponto.mobile.R
import com.ecoponto.mobile.ui.theme.EcoBorder
import com.ecoponto.mobile.ui.theme.EcoGreen
import com.ecoponto.mobile.ui.theme.EcoGreenLight
import com.ecoponto.mobile.ui.theme.EcoMutedText
import com.ecoponto.mobile.ui.theme.EcoSurface
import com.ecoponto.mobile.ui.theme.EcoText

private const val ECOPONTO_IMAGE_BASE_URL = "https://ecoponto-api-08ow.onrender.com"

@Composable
fun EcoAppIcon(modifier: Modifier = Modifier, size: Int = 56) {
    Box(
        modifier = modifier
            .size(size.dp)
            .shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = EcoGreen, spotColor = EcoGreen)
            .background(EcoGreen, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Recycling,
            contentDescription = "EcoPonto",
            modifier = Modifier.size((size * 0.5f).dp),
            tint = Color.White
        )
    }
}

@Composable
fun EcoBadge(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .background(EcoGreenLight, RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        color = EcoText,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun EcoPointImage(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    height: Dp = 156.dp,
    contentDescription: String? = "Imagem do ponto de coleta"
) {
    val resolvedUrl = resolveEcopontoImageUrl(imageUrl)
    val fallbackPainter = painterResource(id = R.drawable.default_point)
    val imageModifier = modifier
        .fillMaxWidth()
        .height(height)
        .clip(RoundedCornerShape(10.dp))
        .background(EcoGreenLight)

    if (resolvedUrl == null) {
        Image(
            painter = fallbackPainter,
            contentDescription = contentDescription,
            modifier = imageModifier,
            contentScale = ContentScale.Crop
        )
    } else {
        AsyncImage(
            model = resolvedUrl,
            contentDescription = contentDescription,
            modifier = imageModifier,
            contentScale = ContentScale.Crop,
            placeholder = fallbackPainter,
            error = fallbackPainter,
            fallback = fallbackPainter
        )
    }
}

private fun resolveEcopontoImageUrl(imageUrl: String?): String? {
    val value = imageUrl
        ?.trim()
        ?.replace("\\", "/")
        ?.takeIf { it.isNotBlank() }
        ?: return null

    if (
        value.startsWith("http://") ||
        value.startsWith("https://") ||
        value.startsWith("content://") ||
        value.startsWith("file://")
    ) {
        return value
    }

    val path = if (value.startsWith("/")) value else "/$value"
    return "$ECOPONTO_IMAGE_BASE_URL$path"
}

@Composable
fun EcoActionCard(
    title: String,
    description: String,
    symbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EcoActionCard(
        title = title,
        description = description,
        icon = null,
        symbol = symbol,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun EcoActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EcoActionCard(
        title = title,
        description = description,
        icon = icon,
        symbol = "",
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun EcoActionCard(
    title: String,
    description: String,
    icon: ImageVector?,
    symbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = EcoGreen, spotColor = EcoGreen)
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = EcoSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, EcoBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                EcoIconBox(icon)
            } else {
                EcoIconBox(symbol)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = EcoText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    modifier = Modifier.padding(top = 4.dp),
                    color = EcoMutedText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun EcoIconBox(symbol: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .background(EcoGreenLight, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = EcoGreen,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun EcoIconBox(icon: ImageVector, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .background(EcoGreenLight, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EcoGreen,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
fun EcoRoleCard(
    title: String,
    description: String,
    symbol: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val clickableModifier = if (onClick == null) modifier else modifier.clickable(role = Role.Button, onClick = onClick)

    Card(
        modifier = clickableModifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = EcoGreen, spotColor = EcoGreen),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = EcoSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, EcoBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EcoIconBox(symbol = symbol, modifier = Modifier.size(44.dp))
            Text(
                text = title,
                modifier = Modifier.padding(top = 4.dp),
                color = EcoText,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = description,
                color = EcoMutedText,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }
    }
}

@Composable
fun EcoCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = EcoGreen, spotColor = EcoGreen),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = EcoSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, EcoBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
fun EcoPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = EcoGreen,
            contentColor = Color.White
        ),
        content = content
    )
}

@Composable
fun EcoSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, EcoBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = EcoText,
            containerColor = MaterialTheme.colorScheme.background
        ),
        content = content
    )
}

@Composable
fun EcoMaskedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    formatter: (String) -> String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    error: String? = null
) {
    var fieldValue by remember {
        mutableStateOf(TextFieldValue(value, selection = TextRange(value.length)))
    }

    LaunchedEffect(value) {
        if (value != fieldValue.text) {
            fieldValue = TextFieldValue(value, selection = TextRange(value.length))
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            color = EcoText,
            fontSize = 14.sp
        )
        OutlinedTextField(
            value = fieldValue,
            onValueChange = { nextValue ->
                val formatted = formatter(nextValue.text)
                fieldValue = TextFieldValue(
                    text = formatted,
                    selection = TextRange(formatted.length)
                )
                onValueChange(formatted)
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            placeholder = if (placeholder.isBlank()) null else {
                { Text(placeholder, color = EcoMutedText) }
            },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            isError = !error.isNullOrBlank(),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EcoGreen,
                unfocusedBorderColor = EcoBorder,
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                errorBorderColor = MaterialTheme.colorScheme.error,
                errorCursorColor = MaterialTheme.colorScheme.error,
                cursorColor = EcoGreen
            )
        )
        error?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }
    }
}

@Composable
fun EcoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    error: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            color = EcoText,
            fontSize = 14.sp
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            placeholder = if (placeholder.isBlank()) null else {
                { Text(placeholder, color = EcoMutedText) }
            },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            isError = !error.isNullOrBlank(),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EcoGreen,
                unfocusedBorderColor = EcoBorder,
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                errorBorderColor = MaterialTheme.colorScheme.error,
                errorCursorColor = MaterialTheme.colorScheme.error,
                cursorColor = EcoGreen
            )
        )
        error?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }
    }
}
