package net.dankito.datafinder.ui.composables

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import net.dankito.datafinder.ui.composables.forms.OutlinedTextField
import org.jetbrains.compose.resources.StringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> Select(
    label: StringResource?,
    items: Collection<T>,
    selectedItem: T,
    onSelectedItemChanged: (T) -> Unit,
    getItemDisplayText: @Composable (T) -> String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    required: Boolean = false,
    textColor: Color? = null,
    textStyle: TextStyle? = null,
    backgroundColor: Color = Color.Transparent,
    leadingIcon: @Composable (() -> Unit)? = null,
    dropDownWidth: Dp? = null,
    addSeparatorAfterItem: Int? = null,
    dropDownItemContent: @Composable ((T) -> Unit)? = null
) {
    var showDropDownMenu by remember { mutableStateOf(false) }

    val effectiveTextStyle = (textStyle ?: LocalTextStyle.current).let {
        if (textColor != null) it.copy(textColor) else it
    }

    DropdownMenuBox(items, onSelectedItemChanged, getItemDisplayText, modifier, { showDropDownMenu = it }, dropDownWidth, addSeparatorAfterItem, dropDownItemContent) {
        OutlinedTextField(
            value = getItemDisplayText(selectedItem),
            onValueChange = { },
            modifier = Modifier.wrapContentWidth(),
            textStyle = effectiveTextStyle,
            label = label,
            readOnly = true,
            required = required,
            maxLines = 1,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(showDropDownMenu) },
            leadingIcon = leadingIcon,
            backgroundColor = backgroundColor
        )
    }

}