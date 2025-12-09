package com.example.gestordetarefasandroid

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 4 // Monitor, Ferramentas, Uso, Detalhes

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> MonitorFragment()
            1 -> FerramentasFragment()
            2 -> UsoFragment()
            3 -> DetalhesFragment()
            else -> throw IllegalStateException("Posição de fragmento inválida")
        }
    }
}