@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package io.github.plaza.designsys.component

import io.github.plaza.designsys.nativeglass.plaza_install_search_tabs
import io.github.plaza.designsys.nativeglass.plaza_select_shell_tab
import io.github.plaza.designsys.nativeglass.plaza_set_shell_tab_badge
import io.github.plaza.designsys.nativeglass.plaza_show_search_tab
import platform.UIKit.UITabBarController
import platform.UIKit.UITabBarControllerDelegateProtocol
import platform.UIKit.UIViewController

/** Keeps the new tab classes inside the weak-linked Objective-C bridge on older systems. */
class IosSearchTabs(private val bar: UITabBarController) {
    fun install(
        controllers: List<UIViewController>,
        identifiers: List<String>,
        searchController: UIViewController,
        delegate: UITabBarControllerDelegateProtocol,
        showSearch: Boolean,
    ): Boolean = plaza_install_search_tabs(bar, controllers, identifiers, searchController, delegate, showSearch)

    fun select(identifier: String) = plaza_select_shell_tab(bar, identifier)

    fun setBadge(identifier: String, badge: String?) = plaza_set_shell_tab_badge(bar, identifier, badge)

    fun showSearch(visible: Boolean) = plaza_show_search_tab(bar, visible)
}
