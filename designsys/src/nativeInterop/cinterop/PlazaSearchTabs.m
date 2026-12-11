#import "PlazaNativeGlass.h"
#import <objc/runtime.h>

// UIKit holds its delegate weakly. The tab controller owns this adapter, which forwards
// selections to the same shell delegate used by the older view-controller API.
static char delegateKey;

API_AVAILABLE(ios(26.0))
@interface PlazaSearchTabDelegate : NSObject <UITabBarControllerDelegate>
@property (nonatomic, weak) id<UITabBarControllerDelegate> routing;
@property (nonatomic, strong) UISearchTab *search;
@end

@implementation PlazaSearchTabDelegate
- (BOOL)tabBarController:(UITabBarController *)bar shouldSelectTab:(UITab *)tab {
    return [self.routing tabBarController:bar shouldSelectViewController:tab.viewController];
}

- (void)tabBarController:(UITabBarController *)bar didSelectTab:(UITab *)tab previousTab:(UITab *)previous {
    [self.routing tabBarController:bar didSelectViewController:tab.viewController];
}
@end

BOOL plaza_install_search_tabs(UITabBarController * _Nonnull bar,
                               NSArray<UIViewController *> * _Nonnull controllers,
                               NSArray<NSString *> * _Nonnull identifiers,
                               UIViewController * _Nonnull searchController,
                               id<UITabBarControllerDelegate> _Nonnull target, BOOL showSearch) {
    if (@available(iOS 26.0, *)) {
        if (UIDevice.currentDevice.userInterfaceIdiom != UIUserInterfaceIdiomPhone) return NO;
        NSMutableArray<UITab *> *tabs = [NSMutableArray array];
        for (NSUInteger i = 0; i < controllers.count; i++) {
            UIViewController *controller = controllers[i];
            UITabBarItem *item = controller.tabBarItem;
            UITab *tab = [[UITab alloc] initWithTitle:item.title image:item.image identifier:identifiers[i]
                               viewControllerProvider:^UIViewController *(UITab *unused) { return controller; }];
            if (@available(iOS 26.1, *)) tab.selectedImage = item.selectedImage;
            [tabs addObject:tab];
        }
        UISearchTab *search = [[UISearchTab alloc] initWithViewControllerProvider:^UIViewController *(UITab *unused) {
            return searchController;
        }];
        search.automaticallyActivatesSearch = YES;
        if (showSearch) [tabs addObject:search];
        PlazaSearchTabDelegate *delegate = [PlazaSearchTabDelegate new];
        delegate.routing = target;
        delegate.search = search;
        objc_setAssociatedObject(bar, &delegateKey, delegate, OBJC_ASSOCIATION_RETAIN_NONATOMIC);
        bar.delegate = delegate;
        [bar setTabs:tabs animated:NO];
        return YES;
    }
    return NO;
}

void plaza_select_shell_tab(UITabBarController * _Nonnull bar, NSString * _Nonnull identifier) {
    if (@available(iOS 26.0, *)) bar.selectedTab = [bar tabForIdentifier:identifier];
}

void plaza_set_shell_tab_badge(UITabBarController * _Nonnull bar, NSString * _Nonnull identifier,
                               NSString * _Nullable badge) {
    if (@available(iOS 26.0, *)) [bar tabForIdentifier:identifier].badgeValue = badge;
}

void plaza_show_search_tab(UITabBarController * _Nonnull bar, BOOL visible) {
    if (@available(iOS 26.0, *)) {
        PlazaSearchTabDelegate *delegate = objc_getAssociatedObject(bar, &delegateKey);
        UITab *search = delegate.search;
        if (!search || [bar.tabs containsObject:search] == visible) return;
        NSMutableArray *tabs = [bar.tabs mutableCopy];
        if (visible) [tabs addObject:search]; else [tabs removeObject:search];
        [bar setTabs:tabs animated:NO];
    }
}
