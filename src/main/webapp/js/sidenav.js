/*
            function toggleNested(event) {
                const sidebar = document.getElementById('sidebar');
                if (sidebar.classList.contains('closed')) {
                    return;
                }

                const currentNested = event.currentTarget.querySelector('.nested');
                const allNested = document.querySelectorAll('.nested');


                allNested.forEach(nested => {
                    if (nested !== currentNested && nested.classList.contains('active')) {
                        nested.classList.remove('active');
                        const moduleText = nested.parentNode.querySelector('.module-text');
                        moduleText.classList.remove('active');
                        const dropdownIndicator = nested.parentNode.querySelector('.dropdown-indicator');
                        dropdownIndicator.querySelector('.fa-chevron-down').style.display = 'inline-block';
                        dropdownIndicator.querySelector('.fa-chevron-up').style.display = 'none';
                        nested.style.maxHeight = '0';
                        nested.style.opacity = 0;
                    }
                });


                if (currentNested) {
                    currentNested.classList.toggle('active');
                    const moduleText = event.currentTarget.querySelector('.module-text');
                    const dropdownIndicator = event.currentTarget.querySelector('.dropdown-indicator');
                    if (currentNested.classList.contains('active')) {
                        moduleText.classList.add('active');
                        dropdownIndicator.querySelector('.fa-chevron-down').style.display = 'none';
                        dropdownIndicator.querySelector('.fa-chevron-up').style.display = 'inline-block';
                        currentNested.style.maxHeight = currentNested.scrollHeight + 'px';
                        currentNested.style.opacity = 1;
                    } else {
                        moduleText.classList.remove('active');
                        dropdownIndicator.querySelector('.fa-chevron-down').style.display = 'inline-block';
                        dropdownIndicator.querySelector('.fa-chevron-up').style.display = 'none';
                        currentNested.style.maxHeight = '0';
                        currentNested.style.opacity = 0;
                    }
                }
            }

            function resetDropdownIndicators() {
                const sidebar = document.getElementById('sidebar');
                const nestedLists = document.querySelectorAll('.nested');
                nestedLists.forEach(nested => {
                    nested.classList.remove('active');
                    nested.style.maxHeight = '0';
                    nested.style.opacity = 0;
                    const moduleText = nested.parentNode.querySelector('.module-text');
                    moduleText.classList.remove('active');
                    const dropdownIndicator = nested.parentNode.querySelector('.dropdown-indicator');
                    dropdownIndicator.querySelector('.fa-chevron-down').style.display = 'inline-block';
                    dropdownIndicator.querySelector('.fa-chevron-up').style.display = 'none';
                });
            }

            function updateModuleTextDisplay() {
                const sidebar = document.getElementById('sidebar');
                const moduleTexts = document.querySelectorAll('.module-text');
                moduleTexts.forEach(text => {
                    text.style.display = sidebar.classList.contains('closed') ? 'none' : 'inline';
                });
            }

            function updateNestedVisibility() {
                const sidebar = document.getElementById('sidebar');
                const nestedLists = document.querySelectorAll('.nested');
                nestedLists.forEach(nested => {
                    if (sidebar.classList.contains('closed')) {
                        nested.classList.remove('active');
                    }
                });
            }

            function updateIconSize() {
                const sidebar = document.getElementById('sidebar');
                const icons = document.querySelectorAll('.module-div i');
                const iconSize = sidebar.classList.contains('closed') ? '25px' : '20px';
                icons.forEach(icon => {
                    icon.style.fontSize = iconSize;
                });
            }

            document.addEventListener('DOMContentLoaded', function () {
                const sidebar = document.getElementById('sidebar');
                const content = document.getElementById('content');
                sidebar.classList.add('closed');
                content.classList.add('closed');
                updateModuleTextDisplay();
                updateNestedVisibility();
                updateIconSize();
                resetDropdownIndicators();
            });

            document.querySelectorAll('.tree li').forEach(item => {
                item.addEventListener('click', toggleNested);
            });

            document.querySelectorAll('.nested li').forEach(item => {
                item.addEventListener('click', function (event) {
                    event.stopPropagation();
                });
            });
            */