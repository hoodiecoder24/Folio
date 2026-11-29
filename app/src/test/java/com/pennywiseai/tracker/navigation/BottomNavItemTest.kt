package com.pennywiseai.tracker.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class BottomNavItemTest {

    private val allRoutes = BottomNavItem.all.map { it.route }.toSet()

    @Test
    fun `tab routes keep their stored values`() {
        // The hidden-tabs preference and MainScreen's saved current tab hold these
        // strings. Renaming one would lose that state on update.
        assertEquals(
            listOf("home", "transactions", "plan", "analytics", "chat", "more"),
            BottomNavItem.all.map { it.route },
        )
    }

    @Test
    fun `nothing hidden by default shows every tab in order`() {
        // Folio: four tabs. Analytics and Chat keep their screens but open from More.
        assertEquals(
            listOf(BottomNavItem.Home, BottomNavItem.Transactions, BottomNavItem.Plan, BottomNavItem.More),
            BottomNavItem.visible(emptySet())
        )
    }

    @Test
    fun `home and more stay even when every route is hidden`() {
        assertEquals(listOf(BottomNavItem.Home, BottomNavItem.More), BottomNavItem.visible(allRoutes))
    }

    @Test
    fun `hidden tabs drop out and the rest keep their order`() {
        assertEquals(
            listOf(BottomNavItem.Home, BottomNavItem.Plan, BottomNavItem.More),
            BottomNavItem.visible(setOf("transactions", "chat"))
        )
    }

    @Test
    fun `only activity and budgets are offered as hideable`() {
        assertFalse(BottomNavItem.Home in BottomNavItem.hideable)
        assertFalse(BottomNavItem.More in BottomNavItem.hideable)
        assertEquals(listOf(BottomNavItem.Transactions, BottomNavItem.Plan), BottomNavItem.hideable)
    }

    @Test
    fun `being on a tab that was just hidden falls back to home`() {
        assertEquals("home", BottomNavItem.fallbackFor("chat", setOf("chat")))
        assertEquals("home", BottomNavItem.fallbackFor("transactions", setOf("transactions", "chat")))
    }

    @Test
    fun `visible tabs and home stay put`() {
        assertNull(BottomNavItem.fallbackFor("analytics", setOf("chat")))
        assertNull(BottomNavItem.fallbackFor("home", allRoutes))
    }
}
