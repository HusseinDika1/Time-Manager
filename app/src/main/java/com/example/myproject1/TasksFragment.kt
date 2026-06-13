package com.example.tasksmangements

import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import com.example.myproject1.MainFragmentArgs
import com.example.tasksmangements.databinding.FragmentTasksBinding
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

class TasksFragment : Fragment() {
    private var _binding: FragmentTasksBinding? = null
    private val binding get() = _binding!!

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentTasksBinding.inflate(inflater, container, false)
        val view = binding.root
        val application = requireNotNull(this.activity).application
        val dao = TaskDatabase.getInstance(application).taskDao
        val viewModelFactory = TasksViewModelFactory(dao)
        val viewModel = ViewModelProvider(
            this, viewModelFactory
        ).get(TasksViewModel::class.java)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val TVDate = view.findViewById<TextView>(R.id.TVDate2)

        var dateDayy = MainFragmentArgs.fromBundle(requireArguments()).dateDay
        val starttimestamp = totimestamp(dateDayy + " 00:00") - 0 * 60 * 60 * 1000
        val endtimestamp = totimestamp(dateDayy + " 23:59")
        viewModel.startDateTime = starttimestamp
        viewModel.endDateTime = endtimestamp

        println("view model task start date: " + (viewModel.startDateTime + 1000 * 60 * 60 * 2))


        TVDate.text = dateDayy
        val TVDate4 = view.findViewById<TextView>(R.id.TVDate4)

        if (dateDayy.equals("01-01-1970")) {

            TVDate4.text = "Daily tasks"
            TVDate.text = ""
        }

        val adapter = TaskItemAdapter()

        binding.tasksList.adapter = adapter
        lifecycleScope.launch {
            viewModel.load(starttimestamp, endtimestamp)

            adapter.data = viewModel.tasks
            adapter.viewdate = starttimestamp

        }


        val new_task = view.findViewById<Button>(R.id.new_task)
        if (System.currentTimeMillis() > starttimestamp + 1000 * 60 * 60 * 24 && starttimestamp > 86400000) {
            new_task.isEnabled = false
            new_task.isClickable = false
            new_task.backgroundTintList = view.context.getColorStateList(R.color.greenwhite)
        }
        new_task.setOnClickListener {
            val actionn = TasksFragmentDirections.actionTasksFragmentToMainFragment(dateDayy)
            view.findNavController().navigate(actionn)
        }




        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun totimestamp(dateString: String): Long {
        val formatter = DateTimeFormatter.ofPattern("d-M-yyyy H:mm")
        val dateTime = LocalDateTime.parse(dateString, formatter)
        val instant = dateTime.toInstant(ZoneOffset.UTC)
        return instant.toEpochMilli()
    }
}