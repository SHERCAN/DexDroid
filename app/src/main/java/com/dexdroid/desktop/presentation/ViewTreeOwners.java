package com.dexdroid.desktop.presentation;

import android.view.View;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ViewModelStoreOwner;
import androidx.lifecycle.ViewTreeLifecycleOwner;
import androidx.lifecycle.ViewTreeViewModelStoreOwner;
import androidx.savedstate.SavedStateRegistryOwner;
import androidx.savedstate.ViewTreeSavedStateRegistryOwner;

/**
 * Puente Java hacia androidx.lifecycle.ViewTree*Owners.
 *
 * El module-info KMP de lifecycle (2.9.x) hace que el compilador de Kotlin
 * resuelva la metadata commonMain (que NO contiene estas clases, solo
 * AndroidMain), por lo que ViewTreeLifecycleOwner/WiewTreeViewModelStoreOwner
 * quedan "Unresolved". javac, en cambio, compila contra el AAR y las encuentra.
 */
public final class ViewTreeOwners {

    private ViewTreeOwners() {
    }

    public static void attach(View view, LifecycleOwner lifecycleOwner,
                              ViewModelStoreOwner viewModelStoreOwner,
                              SavedStateRegistryOwner savedStateRegistryOwner) {
        ViewTreeLifecycleOwner.set(view, lifecycleOwner);
        ViewTreeViewModelStoreOwner.set(view, viewModelStoreOwner);
        ViewTreeSavedStateRegistryOwner.set(view, savedStateRegistryOwner);
    }
}