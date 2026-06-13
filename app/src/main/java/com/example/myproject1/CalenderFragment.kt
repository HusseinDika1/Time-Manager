package com.example.myproject1

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.navigation.findNavController
import com.applandeo.materialcalendarview.CalendarDay
import com.applandeo.materialcalendarview.CalendarView
import com.applandeo.materialcalendarview.listeners.OnCalendarDayClickListener
import com.example.tasksmangements.R
import java.util.Calendar


class CalenderFragment : Fragment() {


    private lateinit var calendarView: CalendarView


    @SuppressLint("RestrictedApi", "MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view  =  inflater.inflate(R.layout.fragment_calender, container, false)

        val button = view.findViewById<Button>(R.id.main_button2)




        calendarView = view.findViewById(R.id.calendar)

        val calendars: ArrayList<CalendarDay> =ArrayList()
        val calendar= Calendar.getInstance()
        calendar.set(2023,11,23)

        val calendarDay = CalendarDay(calendar)
        calendarDay.labelColor =R.color.red
        calendars.add(calendarDay)

        calendarView.setCalendarDays(calendars)
        calendarView.setOnCalendarDayClickListener(object: OnCalendarDayClickListener {
            override fun onClick(calendarDay: CalendarDay) {
                val day = String .format ("%02d" ,calendarDay.calendar.get(Calendar.DAY_OF_MONTH))
                val month = String .format ("%02d" ,calendarDay.calendar.get(Calendar.MONTH)+1)
                val year = calendarDay.calendar.get(Calendar.YEAR)
                val date = "$day-$month-$year"

                val action1 = CalenderFragmentDirections.actionCalenderFragmentToTasksFragment(date)
                view.findNavController().navigate(action1)


            }
        })


        val datee1= "01-01-1970"
        val actionn1 = CalenderFragmentDirections.actionCalenderFragmentToTasksFragment(datee1)

        button.setOnClickListener(){
            view.findNavController().navigate(actionn1)
        }


        return view
    }




}